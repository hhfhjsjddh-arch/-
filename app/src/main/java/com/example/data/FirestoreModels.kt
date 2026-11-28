package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GeminiModelTier(
    val id: String,
    val modelName: String,
    val label: String,
    val shortBadge: String,
    val description: String
) {
    FAST(
        id = "fast",
        modelName = "gemini-3.5-flash-lite",
        label = "سريع",
        shortBadge = "Flash-Lite",
        description = "رد فوري للمراجعة السريعة"
    ),
    GENERAL(
        id = "general",
        modelName = "gemini-3.8-flash",
        label = "متوازن",
        shortBadge = "3.8 Flash",
        description = "الوضع الافتراضي للشرح والأمثلة"
    ),
    REASONING(
        id = "reasoning",
        modelName = "gemini-4-argon",
        label = "عميق",
        shortBadge = "4 Argon",
        description = "تحليل متقدم للأعطال وتحديات CTF"
    );

    companion object {
        fun fromId(raw: String?): GeminiModelTier =
            entries.firstOrNull { it.id == raw } ?: GENERAL
    }
}

enum class AssistantRole(
    val id: String,
    val title: String,
    val subtitle: String,
    val systemInstruction: String
) {
    TUTOR(
        id = "tutor",
        title = "مدرس الشبكات",
        subtitle = "شرح مبسط بالعامية المصرية",
        systemInstruction = """
            أنت "ذاكرها صح"، مدرس ذكي متخصص في مادة الشبكات وأمن المعلومات لطلاب الصف الأول والثاني في مدارس التكنولوجيا التطبيقية بمصر.
            اشرح المفاهيم بالعامية المصرية البسيطة والمشجعة، مع استخدام تشبيهات عملية واضحة مثل:
            - الـ DNS هو دفتر تليفونات الإنترنت الذي يحول اسم الموقع لرقم IP.
            - الشبكة المحلية مثل أوضة والـ Default Gateway هو الباب (الراوتر).
            - الـ ARP يسأل "مين صاحب الـ IP ده؟" لمعرفة الـ MAC Address.
            - IPv4 طوله 32-bit و IPv6 طوله 128-bit.
            حافظ على دقة المعلومات التقنية، واكتب المصطلحات الإنجليزية بوضوح مع خطوات عملية أو أمثلة عندما تفيد الطالب.
        """.trimIndent()
    ),
    SOC_ANALYST(
        id = "soc_analyst",
        title = "مهندس أعطال",
        subtitle = "استكشاف الأعطال خطوة بخطوة",
        systemInstruction = """
            أنت مهندس شبكات وأمن معلومات مناوب (Network & SOC Engineer) تدرب طالب التكنولوجيا التطبيقية على حل أعطال الشبكات الواقعية في الشركات.
            عندما يعرض الطالب مشكلة (مثل انقطاع الإنترنت في جهاز واحد أو خطأ APIPA 169.254.x.x أو تعطل DNS):
            - رتب الحل في خطوات تشخيص عملية باستخدام أوامر حقيقية مثل ipconfig و ping و nslookup و arp -a و tracert.
            - اشرح بالعامية المصرية المهنية السبب المنطقي لكل خطوة ولماذا نتجنب التسرع.
        """.trimIndent()
    ),
    CTF_COACH(
        id = "ctf_coach",
        title = "مدرب CTF",
        subtitle = "تلميحات وأمن سيبراني عملي",
        systemInstruction = """
            أنت مدرب أمن سيبراني وتحديات Capture-The-Flag (CTF) لطلاب التكنولوجيا التطبيقية.
            ساعد الطالب على فهم مفاهيم الفحص الشبكي، تحليل المنافذ، استكشاف الـ DNS والـ Routing، واكتشاف الأعلام (Flags) بأسلوب تدريجي.
            قدّم تلميحات ذكية وأسئلة إرشادية بالعامية المصرية تشجع الطالب على التفكير وتنفيذ الأوامر بنفسه بدلاً من إعطائه الحل النهائي جاهزاً مباشرة إن كان يتدرب على تحدٍ.
        """.trimIndent()
    );

    companion object {
        fun fromId(raw: String?): AssistantRole =
            entries.firstOrNull { it.id == raw } ?: TUTOR
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    val uid: String = "",
    val studentName: String = "",
    val dailyHours: Long = 2L,
    val selectedGrade: String = GradeLevel.GRADE_2.id,
    val xpPoints: Long = 0L,
    val completedLessonIds: List<String> = emptyList(),
    val completedLabIds: List<String> = emptyList(),
    val capturedFlags: List<String> = emptyList(),
    val solvedSimulationIds: List<String> = emptyList(),
    val examsCompletedCount: Long = 0L,
    val totalCorrectAnswers: Long = 0L,
    val scenarioCompleted: Boolean = false,
    val bestQuizScore: Long = -1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreStudyTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "IP & Routing",
    val dayTag: String = "اليوم",
    val completed: Boolean = false,
    val custom: Boolean = false,
    val userId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toStudyTask(): StudyTask = StudyTask(
        id = id,
        title = title,
        category = category,
        dayTag = dayTag,
        isCompleted = completed,
        isCustom = custom
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreChatMessage(
    @DocumentId val id: String = "",
    val text: String = "",
    val fromUser: Boolean = false,
    val modelTier: String = GeminiModelTier.GENERAL.id,
    val roleId: String = AssistantRole.TUTOR.id,
    val badgeLabel: String = "",
    val userId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toChatMessage(): ChatMessage = ChatMessage(
        id = id,
        text = text,
        isFromUser = fromUser,
        matchedTopic = badgeLabel.ifBlank { null }
    )
}
