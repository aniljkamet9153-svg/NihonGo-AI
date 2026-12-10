const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_adult_01";
const BOB_UID = "bob_adult_02";
const MOD_UID = "mod_adult_03";
const MINOR_UID = "minor_student_04";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Aarav",
    jlptLevel: "N5",
    xp: 0,
    sakuraCoins: 30,
    hearts: 5,
    streakDays: 1,
    dailyGoalMinutes: 15,
    dailyXpEarned: 0,
    unlockedWorlds: 1,
    lessonsCompletedCount: 0,
    wordsLearnedCount: 0,
    childDirectedAds: false,
    adConsentGiven: false,
    accountStatus: "ACTIVE",
    minorAccount: false,
    profileCompleted: true,
    dateOfBirth: "2000-05-15",
    birthYear: 2000,
    learningLanguage: "Hindi",
    experienceLevel: "COMPLETE_BEGINNER",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validCommunity(communityId, ownerId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    communityId,
    name: "Sakura N5 Beginners",
    nameNormalized: "sakura n5 beginners",
    description: "Learn Japanese Hiragana and N5 grammar together in Hindi!",
    language: "Hindi",
    category: "Beginners (N5)",
    jlptLevel: "N5",
    visibility: "PUBLIC",
    rulesText: "Be respectful, text-only Japanese learning discussions, no spam.",
    ownerId,
    ownerName: "Aarav",
    memberCount: 1,
    lastMessageAtMs: 0,
    minorSafe: true,
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validMember(communityId, uid, role = "MEMBER", overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    communityId,
    displayName: "Learner",
    role,
    mutedUntilMs: 0,
    warningCount: 0,
    joinedAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validMessage(communityId, messageId, senderId, senderRole = "MEMBER", overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    messageId,
    communityId,
    senderId,
    senderName: "Aarav",
    senderRole,
    text: "こんにちは！आज हम हीरागाना सीखेंगे।",
    deleted: false,
    createdAt: now,
    ...overrides,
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

test("1. Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("communities").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("communityInvites").doc("SAKURA99").get());
  await assertFails(unauthDb.collection("leaderboard").where("visibleOnLeaderboard", "==", true).get());
});

test("2. UserProfile onboarding, DOB/minor immutability, and anti-tamper", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const minorDb = testEnv.authenticatedContext(MINOR_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // First-time onboarding create for minor (must have childDirectedAds: true)
  await assertFails(
    minorDb.collection("users").doc(MINOR_UID).set(
      validProfile(MINOR_UID, {
        dateOfBirth: "2012-03-10",
        birthYear: 2012,
        minorAccount: true,
        childDirectedAds: false, // Forbidden for minors
      })
    )
  );

  await assertSucceeds(
    minorDb.collection("users").doc(MINOR_UID).set(
      validProfile(MINOR_UID, {
        dateOfBirth: "2012-03-10",
        birthYear: 2012,
        minorAccount: true,
        childDirectedAds: true,
      })
    )
  );

  // Minor can change displayName, but CANNOT bypass minorAccount, DOB, or childDirectedAds
  await assertSucceeds(
    minorDb.collection("users").doc(MINOR_UID).update({
      displayName: "NewDisplayName",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    minorDb.collection("users").doc(MINOR_UID).update({
      displayName: "AdultPretender",
      minorAccount: false,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    minorDb.collection("users").doc(MINOR_UID).update({
      dateOfBirth: "1995-01-01",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    minorDb.collection("users").doc(MINOR_UID).update({
      childDirectedAds: false,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Adult profile create & coin guard
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, { sakuraCoins: 5000 }))
  );
  // Cross-user private profile isolation (DOB/email never exposed)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(MINOR_UID).get());
});

test("3. Existing learning collections (LessonProgress, CoinTransactions, Leaderboard) stay protected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("hira_1");
  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      lessonId: "hira_1",
      category: "HIRAGANA",
      jlptLevel: "N5",
      unlocked: true,
      completed: true,
      bestScore: 90,
      xpRewarded: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(ref.update({ xpRewarded: false, updatedAt: new Date(Date.now() - 500) }));

  const txRef = aliceDb.collection("users").doc(ALICE_UID).collection("coinTransactions").doc("tx_1");
  await assertSucceeds(
    txRef.set({
      userId: ALICE_UID,
      txType: "EARN",
      amount: 10,
      balanceAfter: 40,
      reason: "Daily Reward",
      source: "DAILY_REWARD",
      createdAt: now,
    })
  );
  await assertFails(txRef.update({ amount: 500 }));
  await assertFails(bobDb.collection("leaderboard").get());
});

test("4. World Chat: Community creation, minor restrictions, discovery, and private invite code joining", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const minorDb = testEnv.authenticatedContext(MINOR_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID)));
  await assertSucceeds(
    minorDb.collection("users").doc(MINOR_UID).set(
      validProfile(MINOR_UID, { dateOfBirth: "2012-06-01", birthYear: 2012, minorAccount: true, childDirectedAds: true })
    )
  );

  // Minor CANNOT create a community
  await assertFails(
    minorDb.collection("communities").doc("comm_minor_try").set(validCommunity("comm_minor_try", MINOR_UID))
  );

  // Adult creates PUBLIC minorSafe community + OWNER member doc in atomic batch
  const pubBatch = aliceDb.batch();
  pubBatch.set(aliceDb.collection("communities").doc("comm_public"), validCommunity("comm_public", ALICE_UID));
  pubBatch.set(
    aliceDb.collection("communities").doc("comm_public").collection("members").doc(ALICE_UID),
    validMember("comm_public", ALICE_UID, "OWNER")
  );
  await assertSucceeds(pubBatch.commit());

  // Adult creates PRIVATE community with invite code
  const privBatch = aliceDb.batch();
  privBatch.set(
    aliceDb.collection("communities").doc("comm_private"),
    validCommunity("comm_private", ALICE_UID, {
      name: "Tokyo N3 Private Circle",
      nameNormalized: "tokyo n3 private circle",
      visibility: "PRIVATE",
      inviteCode: "SAKURA88",
      minorSafe: false,
    })
  );
  privBatch.set(
    aliceDb.collection("communities").doc("comm_private").collection("members").doc(ALICE_UID),
    validMember("comm_private", ALICE_UID, "OWNER")
  );
  privBatch.set(aliceDb.collection("communityInvites").doc("SAKURA88"), {
    inviteCode: "SAKURA88",
    communityId: "comm_private",
    communityName: "Tokyo N3 Private Circle",
    ownerId: ALICE_UID,
    active: true,
    createdAt: now,
  });
  await assertSucceeds(privBatch.commit());

  // Discovery rules: adult lists PUBLIC; minor MUST filter minorSafe == true
  await assertSucceeds(bobDb.collection("communities").where("visibility", "==", "PUBLIC").get());
  await assertFails(minorDb.collection("communities").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(
    minorDb.collection("communities").where("visibility", "==", "PUBLIC").where("minorSafe", "==", true).get()
  );

  // Private community & messages are hidden from non-members
  await assertFails(bobDb.collection("communities").doc("comm_private").get());
  await assertFails(bobDb.collection("communities").doc("comm_private").collection("messages").get());

  // Invite codes are NEVER listable
  await assertFails(bobDb.collection("communityInvites").get());

  // Minor CANNOT resolve private invite code or join private community
  await assertFails(minorDb.collection("communityInvites").doc("SAKURA88").get());
  await assertFails(
    minorDb
      .collection("communities")
      .doc("comm_private")
      .collection("members")
      .doc(MINOR_UID)
      .set(validMember("comm_private", MINOR_UID, "MEMBER", { joinedViaCode: "SAKURA88" }))
  );

  // Adult with WRONG invite code is denied
  await assertFails(
    bobDb
      .collection("communities")
      .doc("comm_private")
      .collection("members")
      .doc(BOB_UID)
      .set(validMember("comm_private", BOB_UID, "MEMBER", { joinedViaCode: "WRONGCODE" }))
  );

  // Adult with VALID invite code resolves & joins as MEMBER (cannot self-assign OWNER/MODERATOR)
  await assertSucceeds(bobDb.collection("communityInvites").doc("SAKURA88").get());
  await assertFails(
    bobDb
      .collection("communities")
      .doc("comm_private")
      .collection("members")
      .doc(BOB_UID)
      .set(validMember("comm_private", BOB_UID, "MODERATOR", { joinedViaCode: "SAKURA88" }))
  );
  await assertSucceeds(
    bobDb
      .collection("communities")
      .doc("comm_private")
      .collection("members")
      .doc(BOB_UID)
      .set(validMember("comm_private", BOB_UID, "MEMBER", { joinedViaCode: "SAKURA88" }))
  );

  // Now Bob IS a member and can read private community + messages
  await assertSucceeds(bobDb.collection("communities").doc("comm_private").get());
  await assertSucceeds(bobDb.collection("communities").doc("comm_private").collection("messages").get());
});

test("5. World Chat: Text-only enforcement, roles, moderation, mute, rate-limit, reports & blocks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const modDb = testEnv.authenticatedContext(MOD_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID)));
  await assertSucceeds(modDb.collection("users").doc(MOD_UID).set(validProfile(MOD_UID)));

  // Alice creates public community
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("communities").doc("comm_study"), validCommunity("comm_study", ALICE_UID));
  batch.set(
    aliceDb.collection("communities").doc("comm_study").collection("members").doc(ALICE_UID),
    validMember("comm_study", ALICE_UID, "OWNER")
  );
  await assertSucceeds(batch.commit());

  // Bob & Mod join public community
  await assertSucceeds(
    bobDb.collection("communities").doc("comm_study").collection("members").doc(BOB_UID).set(
      validMember("comm_study", BOB_UID, "MEMBER")
    )
  );
  await assertSucceeds(
    modDb.collection("communities").doc("comm_study").collection("members").doc(MOD_UID).set(
      validMember("comm_study", MOD_UID, "MEMBER")
    )
  );

  // Bob sends valid text-only message -> SUCCEEDS
  await assertSucceeds(
    bobDb.collection("communities").doc("comm_study").collection("messages").doc("msg_1").set(
      validMessage("comm_study", "msg_1", BOB_UID, "MEMBER")
    )
  );

  // Media attachment field (imageUrl) -> REJECTED by text-only rule!
  await assertFails(
    bobDb.collection("communities").doc("comm_study").collection("messages").doc("msg_img").set(
      validMessage("comm_study", "msg_img", BOB_UID, "MEMBER", { imageUrl: "https://evil.example/pic.jpg" })
    )
  );

  // Rate-limit test: after Bob records recent lastMessageAt, immediate spam write fails
  await assertSucceeds(
    bobDb.collection("communities").doc("comm_study").collection("members").doc(BOB_UID).update({
      lastMessageAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    bobDb.collection("communities").doc("comm_study").collection("messages").doc("msg_spam").set(
      validMessage("comm_study", "msg_spam", BOB_UID, "MEMBER")
    )
  );

  // Role escalation test: Bob cannot self-promote to MODERATOR
  await assertFails(
    bobDb.collection("communities").doc("comm_study").collection("members").doc(BOB_UID).update({
      role: "MODERATOR",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // OWNER Alice appoints Mod as MODERATOR -> SUCCEEDS
  await assertSucceeds(
    aliceDb.collection("communities").doc("comm_study").collection("members").doc(MOD_UID).update({
      role: "MODERATOR",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // MODERATOR mutes Bob for 10 minutes -> SUCCEEDS; MODERATOR cannot mute OWNER Alice -> FAILS
  await assertSucceeds(
    modDb.collection("communities").doc("comm_study").collection("members").doc(BOB_UID).update({
      mutedUntilMs: Date.now() + 600000,
      warningCount: 1,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    modDb.collection("communities").doc("comm_study").collection("members").doc(ALICE_UID).update({
      mutedUntilMs: Date.now() + 600000,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Muted Bob CANNOT unmute himself and CANNOT send messages
  await assertFails(
    bobDb.collection("communities").doc("comm_study").collection("members").doc(BOB_UID).update({
      mutedUntilMs: 0,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    bobDb.collection("communities").doc("comm_study").collection("messages").doc("msg_muted").set(
      validMessage("comm_study", "msg_muted", BOB_UID, "MEMBER")
    )
  );

  // MODERATOR soft-deletes Bob's message -> SUCCEEDS
  await assertSucceeds(
    modDb.collection("communities").doc("comm_study").collection("messages").doc("msg_1").update({
      deleted: true,
      deletedBy: MOD_UID,
      text: "[Message removed]",
    })
  );

  // Report & Block user (owner-scoped)
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reportId: "rep_1",
      reporterId: ALICE_UID,
      targetType: "MESSAGE",
      communityId: "comm_study",
      targetId: "msg_1",
      targetUserId: BOB_UID,
      reason: "Spam",
      details: "Repeated messages",
      status: "OPEN",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("reports").doc("rep_1").get());

  await assertSucceeds(
    aliceDb.collection("blockedUsers").doc(ALICE_UID).collection("users").doc(BOB_UID).set({
      userId: ALICE_UID,
      blockedUserId: BOB_UID,
      blockedDisplayName: "Bob",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("blockedUsers").doc(ALICE_UID).collection("users").get());
});
