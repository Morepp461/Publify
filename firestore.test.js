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
const ADMIN_UID = "admin_999";
const WORKSPACE_ID = "ws_alice_main";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function nowPast() {
  return new Date(Date.now() - 2000);
}

async function seedAliceWorkspace() {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast();
  await assertSucceeds(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).set({
      ownerId: ALICE_UID,
      name: "Alice Marketing",
      agencyMode: false,
      planTier: "FREE",
      proTrialActive: false,
      billingCurrency: "IDR",
      maxMembers: 1,
      socialAccountLimit: 3,
      scheduledPostQuota: 30,
      aiQuotaLimit: 20,
      aiQuotaUsed: 0,
      paygEnabled: false,
      paygCapIdr: 0,
      paygSpentIdr: 0,
      memberUids: [ALICE_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  return aliceDb;
}

test("Unauthenticated users cannot read or write users or workspaces", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("workspaces").get());
  await assertFails(
    unauthDb.collection("workspaces").doc(WORKSPACE_ID).set({
      ownerId: ALICE_UID,
      name: "Unauth",
    })
  );
});

test("User profile enforces ownership, anti-role-escalation, and immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();

  // Reject self-assigned SUPER_ADMIN on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      accountRole: "SUPER_ADMIN",
      languageCode: "en",
      themeId: "ocean_blue",
      themeMode: "SYSTEM",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid user create succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      accountRole: "USER",
      languageCode: "en",
      themeId: "ocean_blue",
      themeMode: "SYSTEM",
      notifyApprovals: true,
      notifyPublishing: true,
      notifyAiThreshold: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user PII read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow update on accountRole denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountRole: "SUPER_ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid partial theme/language update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "id",
      themeId: "emerald_mint",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Workspace tenant isolation & member capacity limit enforcement", async () => {
  const aliceDb = await seedAliceWorkspace();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();

  // Filtered query succeeds for owner
  await assertSucceeds(
    aliceDb.collection("workspaces").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Unfiltered workspace list fails
  await assertFails(aliceDb.collection("workspaces").get());

  // Cross-tenant access denied for Bob
  await assertFails(bobDb.collection("workspaces").doc(WORKSPACE_ID).get());
  await assertFails(
    bobDb.collection("workspaces").doc(WORKSPACE_ID).update({
      name: "Hijacked Workspace",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Client-side membership roster and paid entitlement changes are server-only.
  await assertFails(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).update({
      planTier: "PRO",
      maxMembers: 7,
      socialAccountLimit: 10,
      scheduledPostQuota: 250,
      aiQuotaLimit: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).update({
      aiQuotaUsed: 0,
      paygSpentIdr: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).update({
      name: "Alice Marketing Updated",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("workspaces").doc("ws_ghost").set({
      ownerId: ALICE_UID,
      name: "Ghost",
      agencyMode: false,
      planTier: "FREE",
      maxMembers: 1,
      socialAccountLimit: 3,
      scheduledPostQuota: 30,
      aiQuotaLimit: 20,
      aiQuotaUsed: 0,
      paygEnabled: false,
      paygCapIdr: 0,
      paygSpentIdr: 0,
      memberUids: [ALICE_UID],
      ghostField: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Posts, Inbox read-only constraints, and subcollection isolation", async () => {
  const aliceDb = await seedAliceWorkspace();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();

  // Create post in Alice's workspace (no @DocumentId `id` key)
  await assertSucceeds(
    aliceDb
      .collection("workspaces")
      .doc(WORKSPACE_ID)
      .collection("posts")
      .doc("post_1")
      .set({
        workspaceId: WORKSPACE_ID,
        ownerId: ALICE_UID,
        authorId: ALICE_UID,
        memberUids: [ALICE_UID, "eve_789"],
        brandId: "brand_1",
        title: "Launch Teaser",
        caption: "Meet Publify!",
        hashtags: "#publify #saas",
        mediaSource: "GALLERY",
        mediaSummary: "banner.jpg",
        destinations: ["Instagram", "LinkedIn"],
        contentType: "POST",
        status: "AWAITING_APPROVAL",
        scheduledEpochMs: Date.now() + 86400000,
        retryCount: 0,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  // A creator cannot bypass review by creating an already-approved or published post.
  await assertFails(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).collection("posts").doc("post_bypass").set({
      workspaceId: WORKSPACE_ID, ownerId: ALICE_UID, authorId: ALICE_UID,
      memberUids: [ALICE_UID], brandId: "brand_1", title: "Bypass", caption: "Test",
      mediaSource: "NONE", destinations: ["Instagram"], contentType: "TEXT",
      status: "PUBLISHED", approvedBy: ALICE_UID, scheduledEpochMs: 0,
      retryCount: 0, createdAt: ts, updatedAt: ts,
    })
  );

  // Reject `@DocumentId` `id` field inside payload
  await assertFails(
    aliceDb
      .collection("workspaces")
      .doc(WORKSPACE_ID)
      .collection("posts")
      .doc("post_bad")
      .set({
        id: "post_bad",
        workspaceId: WORKSPACE_ID,
        ownerId: ALICE_UID,
        authorId: ALICE_UID,
        memberUids: [ALICE_UID],
        brandId: "brand_1",
        title: "Bad ID",
        caption: "Test",
        mediaSource: "NONE",
        destinations: ["X"],
        contentType: "TEXT",
        status: "DRAFT",
        scheduledEpochMs: 0,
        retryCount: 0,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  // Filtered subcollection query succeeds; unfiltered denied
  await assertSucceeds(
    aliceDb
      .collection("workspaces")
      .doc(WORKSPACE_ID)
      .collection("posts")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).collection("posts").get()
  );
  await assertFails(
    bobDb.collection("workspaces").doc(WORKSPACE_ID).collection("posts").doc("post_1").get()
  );
  // A forged memberUids entry must not grant access to a non-member.
  const eveDb = testEnv.authenticatedContext("eve_789").firestore();
  await assertFails(
    eveDb.collection("workspaces").doc(WORKSPACE_ID).collection("posts").doc("post_1").get()
  );
  await assertFails(
    eveDb.collection("workspaces").doc(WORKSPACE_ID).collection("posts")
      .where("memberUids", "array-contains", "eve_789").get()
  );
  await assertFails(
    bobDb
      .collection("workspaces")
      .doc(WORKSPACE_ID)
      .collection("posts")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    bobDb.collection("workspaces").doc(WORKSPACE_ID).collection("posts").get()
  );

  // Inbox ingestion is server-only; client cannot fabricate source content.
  await assertFails(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID)
      .collection("inbox_items").doc("inbox_1").set({
        workspaceId: WORKSPACE_ID,
        ownerId: ALICE_UID,
        memberUids: [ALICE_UID],
        platform: "Instagram",
        sourceType: "COMMENT",
        authorHandle: "@creator",
        content: "Fabricated item",
        sentiment: "POSITIVE",
        confidence: 0.94,
        unread: true,
        createdAt: ts,
        updatedAt: ts,
      })
  );
  // Seed an authentic server-ingested item to test user read-state changes.
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("workspaces").doc(WORKSPACE_ID)
      .collection("inbox_items").doc("inbox_1").set({
        workspaceId: WORKSPACE_ID, ownerId: ALICE_UID, memberUids: [ALICE_UID],
        platform: "Instagram", sourceType: "COMMENT", authorHandle: "@creator",
        content: "Server ingested", sentiment: "POSITIVE", confidence: 0.94,
        unread: true, createdAt: ts, updatedAt: ts,
      });
  });
  await assertSucceeds(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).collection("inbox_items")
      .doc("inbox_1").update({ unread: false, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).collection("inbox_items")
      .doc("inbox_1").update({ content: "Edited message", updatedAt: new Date(Date.now() - 500) })
  );
});

test("Workspace role permissions prevent privilege escalation", async () => {
  const ts = nowPast();
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("workspaces").doc(WORKSPACE_ID).set({
      ownerId: ALICE_UID, name: "Role Test", agencyMode: false, planTier: "BUSINESS",
      maxMembers: 25, socialAccountLimit: 30, scheduledPostQuota: 1000,
      aiQuotaLimit: 500, aiQuotaUsed: 0, paygEnabled: false, paygCapIdr: 0,
      paygSpentIdr: 0, memberUids: [ALICE_UID, "editor_1", "analyst_1", "client_1", "publisher_1"],
      createdAt: ts, updatedAt: ts,
    });
    for (const [uid, role] of [["editor_1","EDITOR"],["analyst_1","ANALYST"],["client_1","CLIENT"],["publisher_1","PUBLISHER"]]) {
      await db.collection("workspaces").doc(WORKSPACE_ID).collection("members").doc(uid).set({
        workspaceId: WORKSPACE_ID, userId: uid, email: uid+"@example.com", displayName: uid,
        role, status: "ACTIVE", invitedBy: ALICE_UID,
        memberUids: [ALICE_UID, "editor_1", "analyst_1", "client_1", "publisher_1"],
        createdAt: ts, updatedAt: ts,
      });
    }
    await db.collection("workspaces").doc(WORKSPACE_ID).collection("posts").doc("post_role").set({
      workspaceId: WORKSPACE_ID, ownerId: ALICE_UID, authorId: "editor_1",
      memberUids: [ALICE_UID, "editor_1", "analyst_1", "client_1", "publisher_1"],
      brandId: "brand_1", title: "Role test", caption: "Caption", hashtags: "",
      mediaSource: "NONE", mediaSummary: "", destinations: ["Instagram"],
      contentType: "POST", status: "AWAITING_APPROVAL", scheduledEpochMs: 0,
      retryCount: 0, createdAt: ts, updatedAt: ts,
    });
  });
  const editor = testEnv.authenticatedContext("editor_1").firestore();
  const analyst = testEnv.authenticatedContext("analyst_1").firestore();
  const client = testEnv.authenticatedContext("client_1").firestore();
  const publisher = testEnv.authenticatedContext("publisher_1").firestore();
  const post = (db) => db.collection("workspaces").doc(WORKSPACE_ID).collection("posts").doc("post_role");
  await assertSucceeds(post(editor).update({caption:"Edited",updatedAt:new Date(Date.now()-500)}));
  await assertFails(post(editor).update({status:"APPROVED",approvedBy:"editor_1",updatedAt:new Date(Date.now()-500)}));
  await assertFails(post(analyst).update({caption:"No access",updatedAt:new Date(Date.now()-500)}));
  await assertSucceeds(post(client).update({status:"APPROVED",approvedBy:"client_1",updatedAt:new Date(Date.now()-500)}));
  await assertSucceeds(post(publisher).update({status:"SCHEDULED",scheduledEpochMs:Date.now()+3600000,updatedAt:new Date(Date.now()-500)}));
  await assertFails(post(publisher).update({status:"PUBLISHED",updatedAt:new Date(Date.now()-500)}));
});

test("Client cannot create AI usage logs or manipulate AI spend", async () => {
  const aliceDb = await seedAliceWorkspace();
  await assertFails(
    aliceDb.collection("workspaces").doc(WORKSPACE_ID).collection("ai_logs").doc("fake_log").set({
      workspaceId: WORKSPACE_ID,
      userId: ALICE_UID,
      memberUids: [ALICE_UID],
      provider: "fake",
      model: "fake-model",
      requestType: "CAPTION",
      promptSummary: "fabricated",
      estimatedTokens: 1,
      estimatedCostIdr: 0,
      outcome: "SUCCESS",
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("Future timestamp tampering is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const futureTs = new Date(Date.now() + 60000);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      accountRole: "USER",
      languageCode: "en",
      themeId: "ocean_blue",
      themeMode: "SYSTEM",
      createdAt: futureTs,
      updatedAt: futureTs,
    })
  );
});

test("Verified email admin can read workspaces for Super Admin operations", async () => {
  await seedAliceWorkspace();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "muhammadovella040601@gmail.com",
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(adminDb.collection("workspaces").get());

  // Spoofed unverified email must be denied
  const spoofDb = testEnv
    .authenticatedContext("spoof_1", {
      email: "muhammadovella040601@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofDb.collection("workspaces").get());
});
