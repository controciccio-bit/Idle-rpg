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

function validProfilePayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    heroName: "Kaelen",
    heroClass: "VANGUARD",
    level: 1,
    stage: 1,
    maxStage: 1,
    gold: 100,
    gems: 50,
    astralShards: 0,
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
  };
}

function validEquipmentPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    name: "Lama Runica",
    slot: "WEAPON",
    rarity: "RARE",
    upgradeLevel: 1,
    atkBonus: 25,
    dpsMultiplierPct: 15,
    critBonusPct: 4,
    goldBonusPct: 5,
    equipped: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validLeaderboardPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    heroName: "Kaelen",
    heroClass: "VANGUARD",
    maxStage: 12,
    totalPower: 1450,
    prestigeCount: 0,
    createdAt: now,
    updatedAt: now,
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

test("PlayerProfile: owner create, partial update, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Valid create succeeds
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));

  // Valid partial progress update succeeds
  await assertSucceeds(
    profileRef.update({
      stage: 5,
      maxStage: 5,
      gold: 420,
      monstersSlain: 22,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    profileRef.update({
      gold: 999,
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Ghost / shadow field fails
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

test("EquipmentItem: owner create, list, equip toggle, upgrade, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const equipCol = aliceDb.collection("users").doc(ALICE_UID).collection("equipment");

  await assertSucceeds(equipCol.doc("eq_1").set(validEquipmentPayload(ALICE_UID)));
  await assertSucceeds(equipCol.get());

  // Equip toggle action succeeds
  await assertSucceeds(
    equipCol.doc("eq_1").update({
      equipped: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Upgrade action succeeds
  await assertSucceeds(
    equipCol.doc("eq_1").update({
      upgradeLevel: 2,
      atkBonus: 40,
      dpsMultiplierPct: 22,
      critBonusPct: 4,
      goldBonusPct: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId 'id' field injection on create
  await assertFails(
    equipCol.doc("eq_2").set({
      ...validEquipmentPayload(ALICE_UID),
      id: "eq_2",
    })
  );

  // Cross-user access fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("equipment").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("equipment").doc("eq_1").delete());
});

test("Leaderboard: owner create/update, signed-in filtered query succeeds, unfiltered query fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID)));

  // Update own entry succeeds
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      maxStage: 18,
      totalPower: 3200,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered query matching rule (`maxStage >= 1`) succeeds for any signed-in user
  await assertSucceeds(
    bobDb.collection("leaderboard").where("maxStage", ">=", 1).orderBy("maxStage", "desc").limit(25).get()
  );

  // Unfiltered query without `maxStage >= 1` filter is rejected if entries exist, or by rule evaluation
  await assertFails(bobDb.collection("leaderboard").get());

  // Cross-user overwrite fails
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      maxStage: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
