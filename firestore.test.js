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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid, now) {
  return {
    userId: uid,
    displayName: "Alice Mint",
    avatarId: "owl_mint",
    email: "alice@example.com",
    friendCode: "MQ7K2A",
    league: "bronze",
    totalXp: 120,
    weeklyXp: 120,
    dailyXp: 40,
    dailyGoalXp: 50,
    streakCount: 3,
    streakFreezeCount: 1,
    lastActiveDate: "2027-01-01",
    lastDailyQuizDate: "",
    completedLessonIds: ["u1_l1", "u1_l2"],
    virtualCashUsd: 10000.0,
    startingCashUsd: 10000.0,
    marketDay: 1,
    createdAt: now,
    updatedAt: now,
  };
}

function validLeaderboardEntry(uid, now, override = {}) {
  return {
    userId: uid,
    displayName: "Alice Mint",
    avatarId: "owl_mint",
    friendCode: "MQ7K2A",
    league: "bronze",
    visibility: "league",
    totalXp: 120,
    weeklyXp: 120,
    streakCount: 3,
    portfolioReturnPercent: 4.25,
    updatedAt: now,
    ...override,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied all reads and writes", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, past)));
  await assertFails(db.collection("leaderboards").where("visibility", "==", "league").get());
  await assertFails(db.collection("leaderboards").doc(ALICE_UID).set(validLeaderboardEntry(ALICE_UID, past)));
});

test("UserProfile: owner create, action-scoped updates, PII isolation, and shadow/immutable rejections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const now = new Date(Date.now() - 1000);

  // Owner create succeeds (with no @DocumentId `id` field)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, past)));

  // Cross-user read/write denied (protects PII email)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: now }));
  // List on /users denied
  await assertFails(aliceDb.collection("users").get());

  // Valid XP/streak partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 150,
      weeklyXp: 150,
      dailyXp: 70,
      streakCount: 4,
      lastDailyQuizDate: "2027-01-01",
      completedLessonIds: ["u1_l1", "u1_l2", "u1_l3"],
      updatedAt: now,
    })
  );

  // Valid cash / marketDay partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      virtualCashUsd: 9250.5,
      marketDay: 2,
      updatedAt: now,
    })
  );

  // Reject immutable friendCode or startingCashUsd mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      friendCode: "HACKED",
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      startingCashUsd: 999999,
      updatedAt: now,
    })
  );
  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Reject ghost field (shadow update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice",
      isAdmin: true,
      updatedAt: now,
    })
  );
});

test("Holdings & Trades: owner CRUD, immutable trades, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const now = new Date(Date.now() - 1000);

  // Create holding
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("holdings").doc("BTCX").set({
      userId: ALICE_UID,
      symbol: "BTCX",
      category: "crypto",
      quantity: 0.05,
      avgCostUsd: 62000.0,
      createdAt: past,
      updatedAt: past,
    })
  );
  // List own holdings succeeds (even without extra filters)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("holdings").get());
  // Update holding quantity/avgCost succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("holdings").doc("BTCX").update({
      quantity: 0.08,
      avgCostUsd: 63000.0,
      updatedAt: now,
    })
  );
  // Cross-user holding read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("holdings").get());

  // Trade create succeeds, update denied (immutable ledger)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").set({
      userId: ALICE_UID,
      symbol: "BTCX",
      side: "buy",
      category: "crypto",
      quantity: 0.05,
      unitPriceUsd: 62000.0,
      totalUsd: 3100.0,
      realizedPnlUsd: 0.0,
      marketDay: 1,
      createdAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").update({
      unitPriceUsd: 1.0,
    })
  );
});

test("Friends & Leaderboards: league query, friend code lookup, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("leaderboards").doc(ALICE_UID).set(validLeaderboardEntry(ALICE_UID, past))
  );
  await assertSucceeds(
    bobDb.collection("leaderboards").doc(BOB_UID).set(
      validLeaderboardEntry(BOB_UID, past, {
        displayName: "Bob Trader",
        friendCode: "BOB99X",
        weeklyXp: 240,
      })
    )
  );

  // Reject cross-user leaderboard overwrite
  await assertFails(
    aliceDb.collection("leaderboards").doc(BOB_UID).update({ weeklyXp: 0, updatedAt: past })
  );
  // Reject PII field `email` on public leaderboard
  await assertFails(
    aliceDb.collection("leaderboards").doc(ALICE_UID).set({
      ...validLeaderboardEntry(ALICE_UID, past),
      email: "leak@example.com",
    })
  );

  // Filtered league query matches Kotlin repository
  await assertSucceeds(
    aliceDb.collection("leaderboards")
      .where("visibility", "==", "league")
      .where("league", "==", "bronze")
      .limit(50)
      .get()
  );
  // Filtered friendCode lookup matches Kotlin repository
  await assertSucceeds(
    aliceDb.collection("leaderboards")
      .where("visibility", "==", "league")
      .where("friendCode", "==", "BOB99X")
      .limit(1)
      .get()
  );
  // Unfiltered list query denied
  await assertFails(aliceDb.collection("leaderboards").get());

  // Add friend succeeds; adding self denied
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID).set({
      userId: ALICE_UID,
      friendUid: BOB_UID,
      displayName: "Bob Trader",
      friendCode: "BOB99X",
      avatarId: "owl_mint",
      createdAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(ALICE_UID).set({
      userId: ALICE_UID,
      friendUid: ALICE_UID,
      displayName: "Self",
      friendCode: "MQ7K2A",
      avatarId: "owl_mint",
      createdAt: past,
    })
  );
});
