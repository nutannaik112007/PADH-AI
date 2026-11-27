const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Aarav Panda",
    targetExam: "UPSC_CSE",
    targetYear: 2027,
    dailyHours: 6,
    selectedLanguage: "EN",
    darkMode: false,
    selectedExams: ["UPSC_CSE", "OPSC_OAS"],
    streakDays: 7,
    xp: 450,
    dailyStudyMinutes: 120,
    dailyTargetMinutes: 360,
    badges: ["FIRST_MOCK", "ODISHA_SCHOLAR"],
    habitRevision: true,
    habitNewspaper: true,
    habitMock: false,
    habitAnswerWriting: false,
    lastActiveDate: "2026-11-27",
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write user profile or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("flashcards").get()
  );
  await assertFails(
    unauthDb.collection("leaderboard").where("isPublic", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("doubts").where("isPublic", "==", true).get()
  );
});

test("User profile: owner create, partial update, future timestamp fail, ghost field fail, cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 520,
      habitMock: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt change rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set(
      validProfilePayload(BOB_UID, new Date(Date.now() + 60000))
    )
  );

  // Cross-user read/write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      xp: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User subcollections: syllabusProgress, flashcards, testAttempts, bookmarks, plannerTasks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Syllabus progress
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("syllabusProgress")
      .doc("upsc_polity_1")
      .set({
        examId: "UPSC_CSE",
        topicTitle: "Historical Underpinnings & Constitution",
        status: "IN_PROGRESS",
        createdAt: ts,
        updatedAt: ts,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("syllabusProgress")
      .doc("upsc_polity_1")
      .update({
        status: "DONE",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("syllabusProgress")
      .get()
  );

  // Flashcards SM-2
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("flashcards")
      .doc("card_1")
      .set({
        deckName: "Polity Articles",
        front: "Article 356",
        back: "President's Rule in States",
        hint: "Emergency Provisions Part XVIII",
        intervalDays: 1,
        easeFactor: 2.5,
        repetitions: 1,
        nextReviewEpochMs: Date.now() + 86400000,
        createdAt: ts,
        updatedAt: ts,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("flashcards")
      .doc("card_1")
      .update({
        intervalDays: 6,
        easeFactor: 2.6,
        repetitions: 2,
        nextReviewEpochMs: Date.now() + 6 * 86400000,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Test attempts (create succeeds, update forbidden)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("testAttempts")
      .doc("att_1")
      .set({
        testId: "daily_quiz_1",
        testTitle: "Daily Current Affairs & Polity Quiz",
        examTag: "UPSC_CSE",
        score: 14.68,
        maxScore: 20.0,
        correctCount: 8,
        wrongCount: 2,
        skippedCount: 0,
        timeTakenSeconds: 420,
        weakTopics: ["Odisha Economy", "Monetary Policy"],
        createdAt: ts,
        updatedAt: ts,
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("testAttempts")
      .doc("att_1")
      .update({ score: 20.0, updatedAt: new Date(Date.now() - 1000) })
  );

  // Bookmarks & Planner tasks
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookmarks")
      .doc("bm_1")
      .set({
        itemType: "NCERT",
        title: "Class 11 Indian Constitution at Work - Ch 1",
        subtitle: "Polity • Class 11",
        noteText: "Key takeaway: Constitutionalism limits state power.",
        offlineSaved: true,
        createdAt: ts,
        updatedAt: ts,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("plannerTasks")
      .doc("task_1")
      .set({
        title: "Read The Hindu + Sambad Editorial",
        category: "Newspaper",
        durationMinutes: 60,
        completed: false,
        scheduledDate: "2026-11-27",
        createdAt: ts,
        updatedAt: ts,
      })
  );
});

test("Leaderboard & Doubt Community: filtered queries succeed, unfiltered fail, upvote guard enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Panda",
      targetExam: "UPSC_CSE",
      xp: 450,
      streakDays: 7,
      weeklyBattleScore: 180,
      isPublic: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered query succeeds, unfiltered query fails
  await assertSucceeds(
    bobDb.collection("leaderboard").where("isPublic", "==", true).get()
  );
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      xp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Doubts
  await assertSucceeds(
    aliceDb.collection("doubts").doc("doubt_1").set({
      userId: ALICE_UID,
      authorName: "Aarav Panda",
      examTag: "OPSC_OAS",
      question: "What is the significance of Paika Rebellion of 1817 in Odisha?",
      aiAnswer: "Led by Bakshi Jagabandhu Bidyadhar against British land revenue policies.",
      upvotes: 1,
      isPublic: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bobDb.collection("doubts").where("isPublic", "==", true).get()
  );
  await assertFails(bobDb.collection("doubts").get());

  // Non-owner can increment upvotes by +1 only
  await assertSucceeds(
    bobDb.collection("doubts").doc("doubt_1").update({
      upvotes: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-owner cannot jump upvotes by +10 or edit question
  await assertFails(
    bobDb.collection("doubts").doc("doubt_1").update({
      upvotes: 12,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("doubts").doc("doubt_1").update({
      question: "Tampered question",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
