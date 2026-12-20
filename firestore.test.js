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

function validProfilePayload(uid, overrides = {}, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    heroName: "Kaelen",
    heroClass: "VANGUARD",
    level: 1,
    stage: 1,
    maxStage: 1,
    gold: 100.5,
    gems: 50,
    astralShards: 0.0,
    prestigeCount: 0,
    tapDamageLevel: 1,
    critChanceLevel: 0,
    goldBonusLevel: 0,
    monstersSlain: 0,
    bossesSlain: 0,
    totalTaps: 0,
    itemsForged: 0,
    companions: { kaelen: 1 },
    talents: {},
    claimedQuestIds: [],
    lastActiveEpochMs: Date.now(),
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validEquipmentPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    name: "Lama Runica",
    slot: "WEAPON",
    rarity: "RARE",
    upgradeLevel: 1,
    atkBonus: 25.5,
    dpsMultiplierPct: 15.2,
    critBonusPct: 4,
    goldBonusPct: 5,
    equipped: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validLeaderboardPayload(uid, overrides = {}, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    heroName: "Kaelen",
    heroClass: "VANGUARD",
    maxStage: 12,
    totalPower: 1450.5,
    prestigeCount: 0,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user: cannot read or write profiles, equipment, or leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("equipment").get());
  await assertFails(
    unauthDb.collection("leaderboard").where("maxStage", ">=", 1).orderBy("maxStage", "desc").limit(25).get()
  );
});

test("PlayerProfile: owner create (int and double), partial update, bounds & ghost field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Valid create with float/double gold succeeds
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));

  // Valid partial progress update with large Double gold succeeds
  await assertSucceeds(
    profileRef.update({
      stage: 150,
      maxStage: 150,
      gold: 1.5e24,
      monstersSlain: 420,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Negative gold fails
  await assertFails(profileRef.update({ gold: -10, updatedAt: new Date(Date.now() - 1000) }));

  // Impossible critChanceLevel > 40 fails
  await assertFails(profileRef.update({ critChanceLevel: 99, updatedAt: new Date(Date.now() - 1000) }));

  // Immutable createdAt mutation fails
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field fails
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ gold: 0, updatedAt: new Date(Date.now() - 1000) }));
});

test("EquipmentItem: owner create, list, equip toggle, upgrade, and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const equipCol = aliceDb.collection("users").doc(ALICE_UID).collection("equipment");

  await assertSucceeds(equipCol.doc("eq_1").set(validEquipmentPayload(ALICE_UID)));
  await assertSucceeds(equipCol.get());

  await assertSucceeds(
    equipCol.doc("eq_1").update({
      upgradeLevel: 2,
      atkBonus: 40.75,
      dpsMultiplierPct: 22.5,
      critBonusPct: 4,
      goldBonusPct: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    equipCol.doc("eq_2").set({
      ...validEquipmentPayload(ALICE_UID),
      id: "eq_2",
    })
  );
});

test("Leaderboard: enforces profile consistency and rejects implausible totalPower", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Seed matching profile at maxStage 12
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, { stage: 12, maxStage: 12 }))
  );

  // Valid leaderboard entry matching profile passes
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID, { maxStage: 12, totalPower: 1450.5 }))
  );

  // Fake maxStage higher than profile fails!
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      maxStage: 999,
      totalPower: 5000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Absurdly inflated totalPower at stage 12 (> 5e6) fails!
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      totalPower: 1e18,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered signed-in query succeeds
  await assertSucceeds(
    bobDb.collection("leaderboard").where("maxStage", ">=", 1).orderBy("maxStage", "desc").limit(25).get()
  );

  // Cross-user overwrite fails
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      maxStage: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Missions & PvP Ghost Data: validates missionState, pvpState, and blocks inflated Arena points/wins or PII", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);
  const lbRef = aliceDb.collection("leaderboard").doc(ALICE_UID);
  const now = new Date(Date.now() - 1500);

  // Create profile at stage 10 with valid missionState and pvpState
  await assertSucceeds(
    profileRef.set(
      validProfilePayload(ALICE_UID, {
        stage: 10,
        maxStage: 10,
        prestigeCount: 0,
        missionState: {
          dailyKey: 20261219,
          weeklyKey: 202651,
          dailyAnchorStage: 10,
          dailyAnchorPrestige: 0,
          weeklyAnchorStage: 10,
          weeklyAnchorPrestige: 0,
          dailyProgress: { slay_enemies: 5 },
          weeklyProgress: { slay_enemies: 5 },
          claimedKeys: ["D_20261219_active_taps"],
          dailyAllClearClaimedKey: 0,
          streakDays: 3,
          lastStreakDayKey: 20261219,
          claimedStreakMilestones: [],
          highestSeenEpochMs: Date.now(),
        },
        pvpState: {
          arenaPoints: 420,
          wins: 6,
          losses: 2,
          seasonKey: 202612,
          battlesUsed: 2,
          lastChargeResetAtMs: Date.now() - 1000,
          pendingSeasonRewardPoints: 0,
          pendingSeasonRewardKey: 0,
          lastClaimedSeasonKey: 0,
          highestSeenEpochMs: Date.now(),
        },
      }, now)
    )
  );

  // Valid leaderboard ghost entry with Arena fields matching profile succeeds
  await assertSucceeds(
    lbRef.set(
      validLeaderboardPayload(ALICE_UID, {
        maxStage: 10,
        totalPower: 2500.0,
        level: 14,
        tapDamage: 120.5,
        partyDps: 450.2,
        critChancePct: 18.5,
        equippedSummary: "Lama Runica • Corazza d'Argento",
        companionSummary: "Kaelen, Lyra",
        arenaPoints: 420,
        pvpWins: 6,
        pvpLosses: 2,
        pvpSeasonKey: 202612,
      }, now)
    )
  );

  // Implausible Arena points at stage 10 (> 500 + 10*25 = 750) fails on profile AND leaderboard
  await assertFails(
    profileRef.update({
      pvpState: {
        arenaPoints: 9999,
        wins: 6,
        losses: 2,
        seasonKey: 202612,
        battlesUsed: 2,
      },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Claiming higher pvpWins in leaderboard than profile fails
  await assertFails(
    lbRef.update({
      pvpWins: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Adding private email field to public leaderboard ghost entry fails
  await assertFails(
    lbRef.update({
      email: "secret@example.com",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("PlayerProfile claimedAchievementIds: valid list <= 60 succeeds, > 60 or non-list fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);
  const now = new Date(Date.now() - 2000);

  // Legacy profile without claimedAchievementIds succeeds
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID, {}, now)));

  // Valid update with up to 60 claimed achievement IDs succeeds
  const sixtyIds = Array.from({ length: 60 }, (_, i) => `ach_${i}`);
  await assertSucceeds(
    profileRef.update({
      claimedAchievementIds: sixtyIds,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 61 items exceeds cap and fails
  const sixtyOneIds = Array.from({ length: 61 }, (_, i) => `ach_${i}`);
  await assertFails(
    profileRef.update({
      claimedAchievementIds: sixtyOneIds,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Wrong type fails
  await assertFails(
    profileRef.update({
      claimedAchievementIds: "not_a_list",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});


