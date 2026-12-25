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
const ADMIN_EMAIL = "millionaire9866@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user cannot read or write user profiles or notes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(unauth.collection("leaderboard").get());
});

test("User profile create, update, isolation, and anti-admin escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 5000);

  const validProfile = {
    userId: ALICE_UID,
    displayName: "Aarav Sharma",
    email: "alice@example.com",
    studentClass: "Class 8",
    role: "STUDENT",
    darkMode: false,
    ttsLanguage: "en-IN",
    leaderboardVisible: true,
    streakDays: 3,
    totalPoints: 250,
    totalFocusMinutes: 60,
    lastActiveDate: "2026-12-25",
    createdAt: now,
    updatedAt: now,
  };

  // Owner can create
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile));

  // Cross-user cannot read or update
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" }));

  // Owner can partially update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalPoints: 300,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject self-escalation to ADMIN role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      ...validProfile,
      userId: BOB_UID,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("User subcollections enforce ownership and exact Kotlin schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Notes
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      title: "Force and Pressure",
      subject: "Science",
      bookId: "science_curiosity",
      chapterTitle: "Exploring Forces",
      content: "Force is a push or a pull.",
      noteType: "CHAPTER",
      bookmarked: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());

  // Reject extra `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set({
      id: "note_2",
      title: "Bad",
      subject: "Science",
      bookId: "science_curiosity",
      chapterTitle: "Exploring Forces",
      content: "Test",
      noteType: "PERSONAL",
      bookmarked: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Flashcards
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").set({
      subject: "Mathematics",
      front: "(a + b)^2",
      back: "a^2 + 2ab + b^2",
      hint: "Algebraic identity",
      mastered: false,
      intervalDays: 1,
      easeFactor: 2.5,
      reviewCount: 0,
      nextReviewEpoch: 1700000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Planner Tasks
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("plannerTasks").doc("task_1").set({
      title: "Revise Square and Cube",
      subject: "Mathematics",
      taskType: "REVISION",
      dueDate: "2026-12-26",
      timeSlot: "17:00",
      completed: false,
      priority: "HIGH",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Exam Results (immutable)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examResults").doc("res_1").set({
      examTitle: "Daily Quiz",
      examType: "DAILY_QUIZ",
      subject: "Science",
      bookId: "science_curiosity",
      chapterTitle: "Exploring Forces",
      score: 4,
      totalQuestions: 5,
      percentage: 80,
      grade: "A",
      durationSeconds: 120,
      weakTopics: ["Friction"],
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("examResults").doc("res_1").update({ score: 5 })
  );

  // Study Sessions
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").doc("sess_1").set({
      subject: "English",
      mode: "POMODORO",
      durationMinutes: 25,
      completed: true,
      createdAt: now,
    })
  );

  // Chapter Progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapterProgress").doc("science_curiosity_1").set({
      bookId: "science_curiosity",
      chapterNumber: 1,
      chapterTitle: "Exploring the Investigative World of Science",
      status: "READING",
      completionPercent: 45,
      bookmarked: false,
      bestScore: 0,
      attempts: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Announcements restrict creation to verified admins only", async () => {
  const userDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext("real_admin", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    userDb.collection("announcements").doc("ann_1").set({
      title: "Fake Notice",
      body: "Not allowed",
      category: "GENERAL",
      authorName: "Alice",
      authorId: ALICE_UID,
      createdAt: now,
    })
  );

  await assertFails(
    spoofAdminDb.collection("announcements").doc("ann_2").set({
      title: "Spoof Notice",
      body: "Unverified email must fail",
      category: "GENERAL",
      authorName: "Spoof",
      authorId: "spoof",
      createdAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_3").set({
      title: "Unit Test Schedule",
      body: "Maths test on Monday.",
      category: "EXAM",
      authorName: "Admin",
      authorId: "real_admin",
      createdAt: now,
    })
  );

  await assertSucceeds(userDb.collection("announcements").get());
});

test("Leaderboard allows owner writes without PII and authenticated reads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav S.",
      points: 450,
      streakDays: 5,
      masteredChapters: 4,
      badge: "Rising Star",
      updatedAt: now,
    })
  );

  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({ points: 9999 })
  );

  await assertSucceeds(bobDb.collection("leaderboard").get());
});
