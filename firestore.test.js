const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_123";
const BOB_UID = "bob_teacher_456";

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

test("Unauthenticated user: cannot read or write profiles, backupRecords, or sharedCurriculum", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backupRecords").get()
  );
  await assertFails(unauthDb.collection("sharedCurriculum").get());
  await assertFails(
    unauthDb.collection("sharedCurriculum").doc("raag_yaman_1").set({
      createdByUid: ALICE_UID,
      levelOrder: 1,
      pillar: "RAAG",
      subType: "RAAG_COMPLETE",
      raagOrTopic: "Yaman",
      thaatOrGroup: "Kalyan",
      sourceId: "ABGMV-L1-YAMAN",
      sourceCitation: "Official ABGMV",
      titleEn: "Raag Yaman",
      titleMr: "राग यमन",
      bodyEn: "Evening raag of Kalyan thaat.",
      bodyMr: "कल्याण थाटातील सायंकाळचा राग.",
      sharingTier: "OFFICIAL",
      createdByRole: "ADMIN",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner: ROYAL_PURPLE_GOLD theme profile and backupRecord succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ananya Sharma",
      activeRole: "STUDENT",
      theme: "ROYAL_PURPLE_GOLD",
      language: "MR",
      showRoman: false,
      saTonic: "C#",
      approvedLevelOrder: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      theme: "ARCHIVAL_SINDOOR",
      saTonic: "D",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupRecords").doc("riyaaz_2026_12_18").set({
      userId: ALICE_UID,
      recordType: "RIYAAZ_LOG",
      recordKey: "riyaaz_2026_12_18",
      roleScope: "STUDENT",
      title: "Raag Yaman Alankar Practice",
      summary: "30 mins morning kharaj + madhya saptak palte",
      status: "LOGGED",
      numericValue: 1800,
      secondaryText: "Focused on Teevra Ma pitch clarity.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupRecords").get()
  );

  // Reject extra @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupRecords").doc("bad_doc").set({
      id: "bad_doc",
      userId: ALICE_UID,
      recordType: "NOTE",
      recordKey: "bad_doc",
      roleScope: "STUDENT",
      title: "Invalid",
      summary: "Has id field",
      status: "SAVED",
      numericValue: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user isolation: Bob cannot read or overwrite Alice's private backup records", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("backupRecords").doc("rec_1").set({
      userId: ALICE_UID,
      recordType: "HOMEWORK",
      recordKey: "rec_1",
      roleScope: "STUDENT",
      title: "Bandish Submission",
      summary: "Eri Aali Piya Bin",
      status: "SUBMITTED",
      numericValue: 1,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("backupRecords").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("backupRecords").doc("rec_1").update({
      summary: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Shared curriculum: signed-in users can read all items; only creator can edit or delete", async () => {
  const adminDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Admin creates full Raag payload matching NaadSharedCurriculumRepository.publishItem()
  await assertSucceeds(
    adminDb.collection("sharedCurriculum").doc("adm_raag_bhoopali").set({
      createdByUid: BOB_UID,
      levelOrder: 1,
      pillar: "RAAG",
      subType: "RAAG_COMPLETE",
      raagOrTopic: "Bhoopali",
      thaatOrGroup: "Kalyan",
      sourceId: "ABGMV-L1-BHOOPALI",
      sourceCitation: "Official ABGMV Admin Curriculum",
      titleEn: "Raag Bhoopali",
      titleMr: "राग भूपाली",
      bodyEn: "Pentatonic evening raag omitting Ma and Ni.",
      bodyMr: "म व नि वर्ज्य असलेला औडव-औडव राग.",
      arohTokens: "S R G P D S'",
      avrohTokens: "S' D P G R S",
      pakadTokens: "G R S D_ S R G P G R S",
      palteTokens: "S R G | R G P | G P D",
      bandishTitle: "Jab Se Tumi San",
      bandishTaal: "Teentaal",
      bandishLyricsDevanagari: "जब से तुमी सन...",
      bandishLyricsRoman: "Jab se tumi san...",
      taalBolGrid: "",
      taalBeatsPerCycle: 0,
      sharingTier: "OFFICIAL",
      createdByRole: "ADMIN",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Signed-in student can read & list shared curriculum
  await assertSucceeds(studentDb.collection("sharedCurriculum").get());
  await assertSucceeds(studentDb.collection("sharedCurriculum").doc("adm_raag_bhoopali").get());

  // Student CANNOT modify or delete another user's shared curriculum item
  await assertFails(
    studentDb.collection("sharedCurriculum").doc("adm_raag_bhoopali").update({
      titleEn: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(studentDb.collection("sharedCurriculum").doc("adm_raag_bhoopali").delete());

  // Creator CAN partially update while preserving createdByUid & createdAt
  await assertSucceeds(
    adminDb.collection("sharedCurriculum").doc("adm_raag_bhoopali").update({
      titleEn: "Raag Bhoopali (Updated)",
      thaatOrGroup: "Kalyan Thaat",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp or extra @DocumentId `id` field
  await assertFails(
    adminDb.collection("sharedCurriculum").doc("bad_future").set({
      createdByUid: BOB_UID,
      levelOrder: 1,
      pillar: "THEORY",
      subType: "CONCEPT",
      raagOrTopic: "Naad",
      thaatOrGroup: "Basics",
      sourceId: "SRC-1",
      sourceCitation: "Test",
      titleEn: "Naad",
      titleMr: "नाद",
      bodyEn: "Future timestamp test",
      bodyMr: "चाचणी",
      sharingTier: "OFFICIAL",
      createdByRole: "ADMIN",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  await assertFails(
    adminDb.collection("sharedCurriculum").doc("bad_id").set({
      id: "bad_id",
      createdByUid: BOB_UID,
      levelOrder: 1,
      pillar: "THEORY",
      subType: "CONCEPT",
      raagOrTopic: "Naad",
      thaatOrGroup: "Basics",
      sourceId: "SRC-1",
      sourceCitation: "Test",
      titleEn: "Naad",
      titleMr: "नाद",
      bodyEn: "Extra id key test",
      bodyMr: "चाचणी",
      sharingTier: "OFFICIAL",
      createdByRole: "ADMIN",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Creator CAN delete own item
  await assertSucceeds(adminDb.collection("sharedCurriculum").doc("adm_raag_bhoopali").delete());
});

test("Server overrides & /appConfig/global: admin can manage versioned overrides and live server variables", async () => {
  const adminUid = "naad_admin_uid";
  const adminDb = testEnv
    .authenticatedContext(adminUid, {
      email: "naadaguru@gmail.com",
      email_verified: true,
    })
    .firestore();
  const studentDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "student@example.com",
      email_verified: true,
    })
    .firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 10000);

  // Admin creates /appConfig/global
  await assertSucceeds(
    adminDb.collection("appConfig").doc("global").set({
      updatedByUid: adminUid,
      curriculumVersion: 2,
      featuredRaagId: "raag_durga_l2",
      announcement: "Winter exam registrations are open!",
      activeExamTerm: "Dec 2026 Session",
      defaultSaTonic: "C#",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Signed-in student can GET /appConfig/global, cannot LIST, update, or delete
  await assertSucceeds(studentDb.collection("appConfig").doc("global").get());
  await assertFails(studentDb.collection("appConfig").get());
  await assertFails(
    studentDb.collection("appConfig").doc("global").update({
      announcement: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(adminDb.collection("appConfig").doc("global").delete());

  // Unauthenticated user cannot GET /appConfig/global
  await assertFails(unauthDb.collection("appConfig").doc("global").get());

  // Admin can update /appConfig/global preserving createdAt
  await assertSucceeds(
    adminDb.collection("appConfig").doc("global").update({
      updatedByUid: adminUid,
      curriculumVersion: 3,
      announcement: "Updated schedule posted.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can publish a soft-delete override (HIDDEN) on a preloaded item
  await assertSucceeds(
    adminDb.collection("sharedCurriculum").doc("raag_yaman_l1").set({
      createdByUid: adminUid,
      levelOrder: 1,
      pillar: "RAAG",
      subType: "RAAG_COMPLETE",
      raagOrTopic: "Raag Yaman",
      thaatOrGroup: "Kalyan Thaat",
      sourceId: "ABGMV-L1-R01",
      sourceCitation: "Official ABGMV Admin Curriculum",
      titleEn: "Raag Yaman — Revised",
      titleMr: "राग यमन — सुधारित",
      bodyEn: "Updated server override for Yaman.",
      bodyMr: "यमन रागाची अद्ययावत माहिती.",
      sharingTier: "OFFICIAL",
      createdByRole: "ADMIN",
      contentVersion: 2,
      contentStatus: "HIDDEN",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid contentStatus
  await assertFails(
    adminDb.collection("sharedCurriculum").doc("raag_bad_status").set({
      createdByUid: adminUid,
      levelOrder: 1,
      pillar: "RAAG",
      subType: "RAAG_COMPLETE",
      raagOrTopic: "Bad Status",
      thaatOrGroup: "Kalyan",
      sourceId: "SRC-BAD",
      sourceCitation: "Test",
      titleEn: "Bad",
      titleMr: "वाईट",
      bodyEn: "Invalid status test.",
      bodyMr: "चाचणी",
      sharingTier: "OFFICIAL",
      createdByRole: "ADMIN",
      contentVersion: 1,
      contentStatus: "INVALID_STATE",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Relationships: only participants can create, accept, read, or remove a mapping", async () => {
  const created = new Date(Date.now() - 10000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext("outsider_789").firestore();
  const relationshipId = "relationship_alice_bob";
  const payload = {
    relationshipId,
    studentUid: ALICE_UID,
    relatedUid: BOB_UID,
    relatedRole: "TEACHER",
    status: "PENDING",
    initiatedByUid: ALICE_UID,
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(aliceDb.collection("relationships").doc(relationshipId).set(payload));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("relationships").doc(relationshipId).set(payload)
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("relationships").doc(relationshipId).set(payload)
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("relationships").get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("relationships").get());
  await assertFails(outsiderDb.collection("users").doc(ALICE_UID).collection("relationships").get());
  await assertFails(aliceDb.collection("relationships").get());

  await assertSucceeds(
    bobDb.collection("relationships").doc(relationshipId).update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    outsiderDb.collection("relationships").doc(relationshipId).update({
      status: "REMOVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("relationships").doc(relationshipId).update({
      status: "REMOVED",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("User onboarding & role safety: non-admins cannot self-assign ADMIN role; verified admin can", async () => {
  const created = new Date(Date.now() - 10000);
  const studentDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "student@example.com",
      email_verified: true,
    })
    .firestore();
  const adminUid = "naad_admin_uid";
  const adminDb = testEnv
    .authenticatedContext(adminUid, {
      email: "naadaguru@gmail.com",
      email_verified: true,
    })
    .firestore();

  // Standard user cannot self-assign ADMIN on create
  await assertFails(
    studentDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauthorized Admin",
      activeRole: "ADMIN",
      theme: "ROYAL_PURPLE_GOLD",
      language: "EN",
      showRoman: false,
      saTonic: "C",
      approvedLevelOrder: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Standard user can onboard as TEACHER and cannot later escalate to ADMIN
  await assertSucceeds(
    studentDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Pt. Arvind Deshmukh",
      activeRole: "TEACHER",
      theme: "ROYAL_PURPLE_GOLD",
      language: "MR",
      showRoman: false,
      saTonic: "C#",
      approvedLevelOrder: 7,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    studentDb.collection("users").doc(ALICE_UID).update({
      activeRole: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin can onboard with activeRole: ADMIN
  await assertSucceeds(
    adminDb.collection("users").doc(adminUid).set({
      userId: adminUid,
      displayName: "Naad Guru",
      activeRole: "ADMIN",
      theme: "ROYAL_PURPLE_GOLD",
      language: "EN",
      showRoman: false,
      saTonic: "C",
      approvedLevelOrder: 7,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Unlisted email (e.g. naadguru@gmail.com) is rejected from ADMIN onboarding & appConfig writes
  const otherEmailUid = "other_guru_uid";
  const otherEmailDb = testEnv
    .authenticatedContext(otherEmailUid, {
      email: "naadguru@gmail.com",
      email_verified: true,
    })
    .firestore();
  await assertFails(
    otherEmailDb.collection("users").doc(otherEmailUid).set({
      userId: otherEmailUid,
      displayName: "Unlisted Account",
      activeRole: "ADMIN",
      theme: "ROYAL_PURPLE_GOLD",
      language: "EN",
      showRoman: false,
      saTonic: "C",
      approvedLevelOrder: 7,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    otherEmailDb.collection("appConfig").doc("global").set({
      updatedByUid: otherEmailUid,
      curriculumVersion: 4,
      featuredRaagId: "raag_yaman_l1",
      announcement: "Unauthorized admin write.",
      activeExamTerm: "Dec 2026 Session",
      defaultSaTonic: "C",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Only naadaguru@gmail.com can update /appConfig/global as ADMIN
  await assertSucceeds(
    adminDb.collection("appConfig").doc("global").set({
      updatedByUid: adminUid,
      curriculumVersion: 4,
      featuredRaagId: "raag_yaman_l1",
      announcement: "Official admin update from naadaguru@gmail.com.",
      activeExamTerm: "Dec 2026 Session",
      defaultSaTonic: "C",
      createdAt: created,
      updatedAt: created,
    })
  );
});

