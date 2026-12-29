const { test, describe, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");

const DATABASE_ID = "ai-studio-android-linguaki-371ed9b9-f1c5-4351-81e1-414bbc0c0afd";
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";

let testEnv;

function validTimestamp() {
  return new Date(Date.now() - 1000);
}

function futureTimestamp() {
  return new Date(Date.now() + 3600 * 1000);
}

function baseProfile(userId, overrides = {}) {
  const ts = validTimestamp();
  return {
    userId,
    displayName: "Ahmed",
    email: "ahmed@example.com",
    avatarId: "owl",
    uiLanguage: "ENGLISH",
    learningLanguage: "GERMAN",
    learningLanguages: ["ENGLISH", "GERMAN"],
    cefrLevel: "A1",
    xp: 0,
    streakDays: 1,
    lastStudyDate: "2026-12-29",
    dailyGoalXp: 100,
    todayXp: 0,
    lessonsCompletedCount: 0,
    gamesPlayedCount: 0,
    perfectScoresCount: 0,
    wordsSavedCount: 0,
    aiMessagesCount: 0,
    musicEnabled: true,
    musicVolume: 0.35,
    musicTrack: "HOME",
    sfxEnabled: true,
    sfxVolume: 0.75,
    speechRate: 0.9,
    darkMode: false,
    largeText: false,
    notificationsEnabled: true,
    reminderHour: 18,
    reminderMinute: 0,
    onboardingCompleted: false,
    weeklyXp: [0, 0, 0, 0, 0, 0, 0],
    skillScores: {},
    claimedChallenges: [],
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function baseCustomLesson(authorId, overrides = {}) {
  const ts = validTimestamp();
  return {
    authorId,
    title: "Colors in German",
    description: "Learn basic colors",
    language: "GERMAN",
    cefrLevel: "A1",
    skill: "VOCAB",
    wordTerm: "Rot",
    wordTranslation: "Red",
    exampleSentence: "Der Apfel ist rot.",
    published: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

describe("LinguaKids Firestore Security Rules", () => {
  before(async () => {
    const rules = fs.readFileSync("./firestore.rules", "utf8");
    const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        host,
        port: Number(portStr),
        rules,
        databaseId: DATABASE_ID,
      },
    });
  });

  after(async () => {
    if (testEnv) await testEnv.cleanup();
  });

  beforeEach(async () => {
    if (testEnv) await testEnv.clearFirestore();
  });

  test("denies unauthenticated access across all collections", async () => {
    const unauth = testEnv.unauthenticatedContext().firestore();
    await assertFails(unauth.collection("users").doc("alice").get());
    await assertFails(unauth.collection("users").doc("alice").set(baseProfile("alice")));
    await assertFails(unauth.collection("users").doc("alice").collection("vocabulary").get());
    await assertFails(unauth.collection("customLessons").where("published", "==", true).get());
    await assertFails(unauth.collection("customLessons").doc("l1").set(baseCustomLesson("alice")));
  });

  test("allows owner to create and update their profile with valid fields", async () => {
    const alice = testEnv.authenticatedContext("alice", {
      email: "alice@example.com",
      email_verified: true,
    }).firestore();

    await assertSucceeds(alice.collection("users").doc("alice").set(baseProfile("alice")));
    await assertSucceeds(alice.collection("users").doc("alice").get());
    await assertSucceeds(
      alice.collection("users").doc("alice").update({
        xp: 50,
        todayXp: 50,
        weeklyXp: [50, 0, 0, 0, 0, 0, 0],
        skillScores: { VOCAB: 1 },
        onboardingCompleted: true,
        updatedAt: validTimestamp(),
      }),
    );
  });

  test("rejects future timestamps, spoofed userId, immutable field changes, and profile listing", async () => {
    const alice = testEnv.authenticatedContext("alice").firestore();
    await assertFails(
      alice.collection("users").doc("alice").set(baseProfile("alice", { createdAt: futureTimestamp() })),
    );
    await assertFails(
      alice.collection("users").doc("alice").set(baseProfile("bob")),
    );
    await assertFails(alice.collection("users").get());

    await assertSucceeds(alice.collection("users").doc("alice").set(baseProfile("alice")));
    await assertFails(
      alice.collection("users").doc("alice").update({
        userId: "bob",
        updatedAt: validTimestamp(),
      }),
    );
    await assertFails(
      alice.collection("users").doc("alice").update({
        createdAt: validTimestamp(),
        updatedAt: validTimestamp(),
      }),
    );
    await assertFails(
      alice.collection("users").doc("alice").update({
        unexpectedField: true,
        updatedAt: validTimestamp(),
      }),
    );
  });

  test("blocks cross-user reads and writes on profile and private subcollections", async () => {
    const alice = testEnv.authenticatedContext("alice").firestore();
    const bob = testEnv.authenticatedContext("bob").firestore();
    const ts = validTimestamp();

    await assertSucceeds(alice.collection("users").doc("alice").set(baseProfile("alice")));
    await assertSucceeds(
      alice.collection("users").doc("alice").collection("vocabulary").doc("de_apple").set({
        userId: "alice",
        wordKey: "apple",
        language: "GERMAN",
        nativeLanguage: "ENGLISH",
        term: "Apfel",
        translation: "Apple",
        phonetic: "AP-fel",
        example: "Der Apfel ist rot.",
        category: "Food",
        mastered: false,
        createdAt: ts,
        updatedAt: ts,
      }),
    );
    await assertSucceeds(
      alice.collection("users").doc("alice").collection("lessonProgress").doc("de_l1").set({
        userId: "alice",
        lessonId: "l1",
        language: "GERMAN",
        cefrLevel: "A1",
        skill: "VOCAB",
        completed: true,
        bestScore: 100,
        attempts: 1,
        xpEarned: 50,
        createdAt: ts,
        updatedAt: ts,
      }),
    );
    await assertSucceeds(
      alice.collection("users").doc("alice").collection("aiConversations").doc("c1").set({
        userId: "alice",
        title: "Greetings",
        language: "GERMAN",
        topic: "Basics",
        lastMessage: "Hallo!",
        messageCount: 1,
        createdAt: ts,
        updatedAt: ts,
      }),
    );
    await assertSucceeds(
      alice.collection("users").doc("alice").collection("aiConversations").doc("c1")
        .collection("messages").doc("m1").set({
          userId: "alice",
          role: "user",
          text: "Hallo Oli!",
          createdAt: ts,
        }),
    );
    await assertSucceeds(
      alice.collection("users").doc("alice").collection("gameResults").doc("g1").set({
        userId: "alice",
        gameType: "WORD_MATCH",
        language: "GERMAN",
        score: 120,
        xpEarned: 40,
        accuracy: 100,
        createdAt: ts,
      }),
    );
    await assertSucceeds(
      alice.collection("users").doc("alice").collection("achievements").doc("first_lesson").set({
        userId: "alice",
        badgeId: "first_lesson",
        xpBonus: 100,
        createdAt: ts,
      }),
    );

    await assertFails(bob.collection("users").doc("alice").get());
    await assertFails(bob.collection("users").doc("alice").update({ xp: 999, updatedAt: ts }));
    await assertFails(bob.collection("users").doc("alice").collection("vocabulary").get());
    await assertFails(bob.collection("users").doc("alice").collection("lessonProgress").get());
    await assertFails(bob.collection("users").doc("alice").collection("aiConversations").get());
    await assertFails(
      bob.collection("users").doc("alice").collection("aiConversations").doc("c1")
        .collection("messages").get(),
    );
    await assertFails(bob.collection("users").doc("alice").collection("gameResults").get());
    await assertFails(bob.collection("users").doc("alice").collection("achievements").get());

    // Immutable logs cannot be updated even by owner
    await assertFails(
      alice.collection("users").doc("alice").collection("gameResults").doc("g1").update({ score: 999 }),
    );
    await assertFails(
      alice.collection("users").doc("alice").collection("aiConversations").doc("c1")
        .collection("messages").doc("m1").update({ text: "tampered" }),
    );
    await assertFails(
      alice.collection("users").doc("alice").collection("achievements").doc("first_lesson")
        .update({ xpBonus: 999 }),
    );
  });

  test("enforces strict admin rules on customLessons and rejects unverified email spoofing", async () => {
    const admin = testEnv.authenticatedContext("adminUid", {
      email: "assereyad9@gmail.com",
      email_verified: true,
    }).firestore();
    const spoof = testEnv.authenticatedContext("spoofUid", {
      email: "assereyad9@gmail.com",
      email_verified: false,
    }).firestore();
    const student = testEnv.authenticatedContext("studentUid", {
      email: "student@example.com",
      email_verified: true,
    }).firestore();

    // Admin creates published + draft lessons
    await assertSucceeds(
      admin.collection("customLessons").doc("pub1").set(baseCustomLesson("adminUid", { published: true })),
    );
    await assertSucceeds(
      admin.collection("customLessons").doc("draft1").set(baseCustomLesson("adminUid", { published: false })),
    );

    // Unverified admin spoof is denied write and draft read
    await assertFails(
      spoof.collection("customLessons").doc("spoof1").set(baseCustomLesson("spoofUid", { published: true })),
    );
    await assertFails(spoof.collection("customLessons").doc("draft1").get());

    // Regular student can list ONLY published lessons, not unfiltered or drafts
    await assertSucceeds(student.collection("customLessons").where("published", "==", true).get());
    await assertSucceeds(student.collection("customLessons").doc("pub1").get());
    await assertFails(student.collection("customLessons").get());
    await assertFails(student.collection("customLessons").doc("draft1").get());
    await assertFails(
      student.collection("customLessons").doc("pub1").update({
        title: "Hacked",
        updatedAt: validTimestamp(),
      }),
    );
    await assertFails(student.collection("customLessons").doc("pub1").delete());

    // Admin can list all, update, and delete
    const allSnap = await assertSucceeds(admin.collection("customLessons").get());
    assert.equal(allSnap.size, 2);
    await assertSucceeds(
      admin.collection("customLessons").doc("draft1").update({
        published: true,
        updatedAt: validTimestamp(),
      }),
    );
    await assertSucceeds(admin.collection("customLessons").doc("pub1").delete());
  });
});
