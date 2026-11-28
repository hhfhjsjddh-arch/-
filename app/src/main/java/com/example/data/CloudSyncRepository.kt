package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAuthorizedUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")
        check(uid == expectedUserId) { "تغيّر الحساب النشط؛ تم إيقاف العملية." }
        return uid
    }

    fun observeUserProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        val uid = requireAuthorizedUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            FirestoreUserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTasks(userId: String): Flow<List<StudyTask>> = flow {
        val uid = requireAuthorizedUserId(userId)
        val path = "users/$uid/tasks"
        emitAll(
            db.collection("users").document(uid).collection("tasks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreStudyTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toStudyTask() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeChatMessages(userId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireAuthorizedUserId(userId)
        val path = "users/$uid/chatMessages"
        emitAll(
            db.collection("users").document(uid).collection("chatMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toChatMessage() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserProfile(userId: String, progress: UserProgress): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireAuthorizedUserId(userId)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val normalizedGrade = if (progress.selectedGrade == GradeLevel.GRADE_1) {
                GradeLevel.GRADE_1.id
            } else {
                GradeLevel.GRADE_2.id
            }

            val mutablePayload = mapOf(
                "uid" to uid,
                "studentName" to progress.studentName.trim().take(80),
                "dailyHours" to progress.dailyHours.coerceIn(1, 4).toLong(),
                "selectedGrade" to normalizedGrade,
                "xpPoints" to progress.xpPoints.coerceAtLeast(0).toLong(),
                "completedLessonIds" to progress.completedLessonIds.toList().take(50),
                "completedLabIds" to progress.completedLabIds.toList().take(50),
                "capturedFlags" to progress.capturedFlags.toList().take(50),
                "solvedSimulationIds" to progress.solvedSimulationIds.toList().take(50),
                "examsCompletedCount" to progress.examsCompletedCount.coerceAtLeast(0).toLong(),
                "totalCorrectAnswers" to progress.totalCorrectAnswers.coerceAtLeast(0).toLong(),
                "scenarioCompleted" to progress.scenarioCompleted,
                "bestQuizScore" to (progress.bestQuizScore?.coerceIn(0, 100)?.toLong() ?: -1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(mutablePayload).await()
            } else {
                docRef.set(mutablePayload + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultTasksIfEmpty(
        userId: String,
        fallbackTasks: List<StudyTask> = Unit9Curriculum.defaultStudyTasks
    ): Result<Unit> {
        val collectionPath = "users/$userId/tasks"
        return try {
            val uid = requireAuthorizedUserId(userId)
            val tasksCol = db.collection("users").document(uid).collection("tasks")
            val existing = tasksCol.limit(1).get().await()
            if (existing.isEmpty) {
                val batch = db.batch()
                fallbackTasks.forEach { task ->
                    val docRef = tasksCol.document(task.id.ifBlank { UUID.randomUUID().toString() })
                    val payload = mapOf(
                        "title" to task.title.trim().take(200).ifBlank { "مهمة دراسية" },
                        "category" to task.category.trim().take(60).ifBlank { "IP & Routing" },
                        "dayTag" to task.dayTag.trim().take(40).ifBlank { "اليوم" },
                        "completed" to task.isCompleted,
                        "custom" to task.isCustom,
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(docRef, payload)
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, collectionPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTask(userId: String, taskId: String, nowCompleted: Boolean): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireAuthorizedUserId(userId)
            require(taskId.isNotBlank()) { "Task ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docRef.update(
                mapOf(
                    "completed" to nowCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCustomTask(
        userId: String,
        title: String,
        category: String,
        dayTag: String
    ): Result<Unit> {
        var docPath = "users/$userId/tasks"
        return try {
            val uid = requireAuthorizedUserId(userId)
            val cleanTitle = title.trim().replace("\n", " ").take(200)
            require(cleanTitle.isNotBlank()) { "Task title must not be blank" }
            val taskId = "custom_${UUID.randomUUID().toString().take(8)}"
            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docPath = docRef.path
            val payload = mapOf(
                "title" to cleanTitle,
                "category" to category.trim().take(60).ifEmpty { "IP & Routing" },
                "dayTag" to dayTag.trim().take(40).ifEmpty { "اليوم" },
                "completed" to false,
                "custom" to true,
                "userId" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireAuthorizedUserId(userId)
            require(taskId.isNotBlank()) { "Task ID must not be blank" }
            db.collection("users").document(uid).collection("tasks").document(taskId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resetDefaultTasks(userId: String): Result<Unit> {
        val collectionPath = "users/$userId/tasks"
        return try {
            val uid = requireAuthorizedUserId(userId)
            val tasksCol = db.collection("users").document(uid).collection("tasks")
            val existing = tasksCol.get().await()
            val batch = db.batch()
            existing.documents.forEach { batch.delete(it.reference) }
            Unit9Curriculum.defaultStudyTasks.forEach { task ->
                val docRef = tasksCol.document(task.id)
                val payload = mapOf(
                    "title" to task.title.trim().take(200),
                    "category" to task.category.trim().take(60),
                    "dayTag" to task.dayTag.trim().take(40),
                    "completed" to false,
                    "custom" to false,
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, collectionPath)
            Result.failure(e)
        }
    }

    suspend fun saveChatMessage(
        userId: String,
        text: String,
        fromUser: Boolean,
        tier: GeminiModelTier,
        role: AssistantRole,
        badgeLabel: String
    ): Result<Unit> {
        var docPath = "users/$userId/chatMessages"
        return try {
            val uid = requireAuthorizedUserId(userId)
            val cleanText = text.trim().take(15000)
            require(cleanText.isNotBlank()) { "Message text must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("chatMessages")
                .document()
            docPath = docRef.path
            val payload = mapOf(
                "text" to cleanText,
                "fromUser" to fromUser,
                "modelTier" to tier.id,
                "roleId" to role.id,
                "badgeLabel" to badgeLabel.take(100),
                "userId" to uid,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(userId: String): Result<Unit> {
        val collectionPath = "users/$userId/chatMessages"
        return try {
            val uid = requireAuthorizedUserId(userId)
            val col = db.collection("users").document(uid).collection("chatMessages")
            val docs = col.get().await()
            if (!docs.isEmpty) {
                val batch = db.batch()
                docs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, collectionPath)
            Result.failure(e)
        }
    }
}
