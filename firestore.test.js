const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_peak_uid";
const BOB_UID = "bob_peak_uid";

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

test("Unauthenticated user: denied across all workspace collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("batches").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("journalEntries").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("auditLogs").get());
});

test("Workspace profile: owner create, partial update, cross-user denial, and ghost field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alisher Karimov",
      email: "alisher@peak.uz",
      scenarioIdx: 1,
      priceUzs: 3600,
      year1VolM: 3.6,
      kpiActuals: ["", "", "", "", "", "", ""],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      scenarioIdx: 2,
      priceUzs: 3900,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds price rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      priceUzs: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      scenarioIdx: 0,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      scenarioIdx: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Batches: create, release terminal lock, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);
  const batchRef = aliceDb.collection("users").doc(ALICE_UID).collection("batches").doc("PEAK_FROST_001");

  await assertSucceeds(
    batchRef.set({
      userId: ALICE_UID,
      batchCode: "PEAK-FROST-20261213-001",
      productName: "PEAK Frost 0.5 L PET",
      line: "2",
      qty: 12000,
      rejects: 180,
      released: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Release batch
  await assertSucceeds(
    batchRef.update({
      released: true,
      releasedBy: "Aziza Karimova",
      releasedAt: "2026-12-13 10:00",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: released batch cannot be modified or deleted
  await assertFails(
    batchRef.update({
      rejects: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(batchRef.delete());

  // Cross-user list/read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("batches").get());
});

test("Tasks, Journal Entries, and Immutable Audit Logs enforce schema & immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  // Task create & status update
  const taskRef = aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1");
  await assertSucceeds(
    taskRef.set({
      userId: ALICE_UID,
      title: "Clean filler on Line 2",
      ownerKey: "w0",
      dueValue: "2026-12-13",
      status: 0,
      priority: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    taskRef.update({
      status: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Journal entry: Dr != Cr required, immutable after creation
  const journalRef = aliceDb.collection("users").doc(ALICE_UID).collection("journalEntries").doc("je_1");
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("journalEntries").doc("je_bad").set({
      userId: ALICE_UID,
      drAccount: "5110",
      crAccount: "5110",
      amountM: 10.0,
      timestampLabel: "2026-12-13 10:00",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    journalRef.set({
      userId: ALICE_UID,
      drAccount: "9430",
      crAccount: "6710",
      amountM: 96.0,
      note: "Payroll accrual",
      timestampLabel: "2026-12-13 10:00",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(journalRef.update({ amountM: 1.0, updatedAt: new Date(Date.now() - 500) }));

  // Audit log: append-only, update & delete strictly denied
  const auditRef = aliceDb.collection("users").doc(ALICE_UID).collection("auditLogs").doc("log_1");
  await assertSucceeds(
    auditRef.set({
      userId: ALICE_UID,
      actorRole: "ceo",
      actorUsername: "director",
      actionKey: "l_login",
      details: "director",
      timestampLabel: "2026-12-13 10:00",
      createdAt: ts,
    })
  );
  await assertFails(auditRef.update({ details: "tampered" }));
  await assertFails(auditRef.delete());
});
