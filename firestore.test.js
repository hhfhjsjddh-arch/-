const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds
} = require('@firebase/rules-unit-testing');
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  query,
  orderBy,
  serverTimestamp,
  Timestamp
} = require('firebase/firestore');

const PROJECT_ID = 'gen-lang-client-0227083546';
const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
const PORT = Number(portStr || 8085);

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host,
      port: PORT,
      rules: fs.readFileSync('firestore.rules', 'utf8')
    }
  });
});

test.after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

function validProfilePayload(uid, overrides = {}) {
  return {
    uid,
    studentName: 'أحمد محمد',
    dailyHours: 2,
    selectedGrade: 'grade_2',
    xpPoints: 30,
    completedLessonIds: ['lesson_1'],
    completedLabIds: ['lab_ping'],
    capturedFlags: [],
    solvedSimulationIds: [],
    examsCompletedCount: 1,
    totalCorrectAnswers: 4,
    scenarioCompleted: false,
    bestQuizScore: 4,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides
  };
}

function validTaskPayload(userId, overrides = {}) {
  return {
    title: 'مقارنة بنية IPv4 و IPv6',
    category: 'IPv4 / IPv6',
    dayTag: 'اليوم 1',
    completed: false,
    custom: false,
    userId,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides
  };
}

function validChatPayload(userId, overrides = {}) {
  return {
    text: 'إيه هو الـ DNS؟',
    fromUser: true,
    modelTier: 'general',
    roleId: 'tutor',
    badgeLabel: '',
    userId,
    createdAt: serverTimestamp(),
    ...overrides
  };
}

test('unauthenticated users are denied on all paths', async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(getDoc(doc(unauthDb, 'users', 'alice')));
  await assertFails(setDoc(doc(unauthDb, 'users', 'alice'), validProfilePayload('alice')));
  await assertFails(getDocs(collection(unauthDb, 'users', 'alice', 'tasks')));
  await assertFails(getDocs(collection(unauthDb, 'users', 'alice', 'chatMessages')));
  await assertFails(setDoc(doc(unauthDb, 'otherCollection', 'doc1'), { foo: 'bar' }));
});

test('owner can create, read, update, and delete user profile with server timestamps', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const profileRef = doc(aliceDb, 'users', 'alice');

  await assertSucceeds(setDoc(profileRef, validProfilePayload('alice')));
  const snap = await assertSucceeds(getDoc(profileRef));
  assert.equal(snap.exists(), true);
  assert.equal(snap.data().studentName, 'أحمد محمد');

  await assertSucceeds(updateDoc(profileRef, {
    xpPoints: 50,
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(deleteDoc(profileRef));
});

test('cross-user profile, task, and chat access is denied', async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await setDoc(doc(adminDb, 'users', 'alice'), validProfilePayload('alice'));
    await setDoc(doc(adminDb, 'users', 'alice', 'tasks', 'task_1'), validTaskPayload('alice'));
    await setDoc(doc(adminDb, 'users', 'alice', 'chatMessages', 'msg_1'), validChatPayload('alice'));
  });

  const bobDb = testEnv.authenticatedContext('bob').firestore();
  await assertFails(getDoc(doc(bobDb, 'users', 'alice')));
  await assertFails(updateDoc(doc(bobDb, 'users', 'alice'), { xpPoints: 999, updatedAt: serverTimestamp() }));
  await assertFails(getDocs(collection(bobDb, 'users', 'alice', 'tasks')));
  await assertFails(setDoc(doc(bobDb, 'users', 'alice', 'tasks', 'task_2'), validTaskPayload('alice')));
  await assertFails(getDocs(collection(bobDb, 'users', 'alice', 'chatMessages')));
});

test('profile rejects invalid fields, client timestamps, or immutable createdAt tampering', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const profileRef = doc(aliceDb, 'users', 'alice');

  // Invalid dailyHours
  await assertFails(setDoc(profileRef, validProfilePayload('alice', { dailyHours: 6 })));
  // Future client timestamp rejected by <= request.time
  await assertFails(setDoc(profileRef, validProfilePayload('alice', {
    createdAt: Timestamp.fromMillis(Date.now() + 60_000)
  })));
  // Mismatched uid
  await assertFails(setDoc(profileRef, validProfilePayload('bob')));

  // Create valid, then try mutating createdAt or uid
  await assertSucceeds(setDoc(profileRef, validProfilePayload('alice')));
  await assertFails(updateDoc(profileRef, {
    createdAt: Timestamp.fromMillis(1000),
    updatedAt: serverTimestamp()
  }));
  await assertFails(updateDoc(profileRef, {
    uid: 'bob',
    updatedAt: serverTimestamp()
  }));
});

test('tasks support owner CRUD and reject id field inside document body', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const taskRef = doc(aliceDb, 'users', 'alice', 'tasks', 'task_1');

  // Reject redundant 'id' key when @DocumentId is used in Kotlin
  await assertFails(setDoc(taskRef, validTaskPayload('alice', { id: 'task_1' })));
  // Reject empty title
  await assertFails(setDoc(taskRef, validTaskPayload('alice', { title: '' })));

  // Valid create, list query, update, delete
  await assertSucceeds(setDoc(taskRef, validTaskPayload('alice')));
  const listSnap = await assertSucceeds(
    getDocs(query(collection(aliceDb, 'users', 'alice', 'tasks'), orderBy('createdAt', 'desc')))
  );
  assert.equal(listSnap.size, 1);

  await assertSucceeds(updateDoc(taskRef, {
    completed: true,
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(deleteDoc(taskRef));
});

test('chatMessages enforce valid modelTier, roleId, immutability, and owner-only access', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const msgRef = doc(aliceDb, 'users', 'alice', 'chatMessages', 'm1');

  await assertFails(setDoc(msgRef, validChatPayload('alice', { modelTier: 'unknown_model' })));
  await assertFails(setDoc(msgRef, validChatPayload('alice', { roleId: 'admin' })));
  await assertFails(setDoc(msgRef, validChatPayload('alice', { text: '' })));

  await assertSucceeds(setDoc(msgRef, validChatPayload('alice', {
    fromUser: false,
    modelTier: 'reasoning',
    roleId: 'soc_analyst',
    badgeLabel: 'Gemini Pro • محلل أعطال'
  })));

  const qSnap = await assertSucceeds(
    getDocs(query(collection(aliceDb, 'users', 'alice', 'chatMessages'), orderBy('createdAt', 'asc')))
  );
  assert.equal(qSnap.size, 1);

  // Updates are disallowed on chatMessages
  await assertFails(updateDoc(msgRef, { text: 'tampered' }));

  // Owner can delete (e.g. clear conversation)
  await assertSucceeds(deleteDoc(msgRef));
});
