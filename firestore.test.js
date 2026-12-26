const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_001";
const OWNER_EMAIL = "msalok100@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
}

function spoofedOwnerDb() {
  return testEnv.authenticatedContext("spoof_999", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();
}

function memberDb(uid, email = "member@example.com") {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: true,
  }).firestore();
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

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").get());
  await assertFails(db.collection("room_matches").get());
  await assertFails(db.collection("announcements").get());
  await assertFails(db.collection("room_matches").doc("m1").collection("secrets").doc("credentials").get());
});

test("Owner can activate OWNER profile and list all users; spoofed unverified email is blocked", async () => {
  const past = new Date(Date.now() - 5000);
  await assertSucceeds(
    ownerDb().collection("users").doc(OWNER_UID).set({
      userId: OWNER_UID,
      memberId: "FFI-OWN-101",
      displayName: "FF India Owner",
      ign: "FFI_OWNER",
      ffUid: "OWNER",
      mobileNumber: "",
      email: OWNER_EMAIL,
      role: "OWNER",
      requestedTier: "NORMAL",
      status: "APPROVED",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(ownerDb().collection("users").get());

  // Unverified email spoofing must fail
  await assertFails(spoofedOwnerDb().collection("users").get());
  await assertFails(
    spoofedOwnerDb().collection("users").doc("spoof_999").set({
      userId: "spoof_999",
      memberId: "FFI-OWN-999",
      displayName: "Spoof",
      ign: "SPOOF",
      ffUid: "OWNER",
      mobileNumber: "",
      email: OWNER_EMAIL,
      role: "OWNER",
      requestedTier: "NORMAL",
      status: "APPROVED",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Member can register as NORMAL/PENDING only; cannot self-assign VIP/APPROVED or read other users", async () => {
  const past = new Date(Date.now() - 5000);
  const alice = memberDb(ALICE_UID, "alice@example.com");

  // Valid member registration payload (mirrors FirestoreRepository.submitMemberApplication)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      memberId: "FFI-ALICE-201",
      displayName: "Alice",
      ign: "IND_ALICE",
      ffUid: "123456789",
      mobileNumber: "9876543210",
      email: "alice@example.com",
      role: "NORMAL",
      requestedTier: "VIP",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Self-assigned APPROVED or VIP must fail
  await assertFails(
    memberDb(BOB_UID).collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      memberId: "FFI-BOB-202",
      displayName: "Bob",
      ign: "IND_BOB",
      ffUid: "987654321",
      mobileNumber: "9876543211",
      email: "bob@example.com",
      role: "VIP",
      requestedTier: "VIP",
      status: "APPROVED",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cannot include extra/ghost field or @DocumentId 'id'
  await assertFails(
    memberDb(BOB_UID).collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      memberId: "FFI-BOB-203",
      displayName: "Bob",
      ign: "IND_BOB",
      ffUid: "987654321",
      mobileNumber: "9876543211",
      role: "NORMAL",
      requestedTier: "NORMAL",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cannot self-promote to APPROVED or VIP via update
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      status: "APPROVED",
      role: "VIP",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner can approve and promote Alice
  await assertSucceeds(
    ownerDb().collection("users").doc(ALICE_UID).update({
      status: "APPROVED",
      role: "VIP",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-owner cannot list users or read Bob's doc
  await assertFails(alice.collection("users").get());
  await assertFails(alice.collection("users").doc(BOB_UID).get());
});

test("Room matches: join/leave self only and secret credentials gated until unlocked & joined", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      memberId: "FFI-ALICE-201",
      displayName: "Alice",
      ign: "IND_ALICE",
      ffUid: "123456789",
      mobileNumber: "9876543210",
      role: "NORMAL",
      requestedTier: "NORMAL",
      status: "APPROVED",
      createdAt: past,
      updatedAt: past,
    });
  });

  // Owner creates room match + secrets
  await assertSucceeds(
    ownerDb().collection("room_matches").doc("match_1").set({
      title: "Night Scrim",
      mapName: "Bermuda",
      mode: "Clash Squad",
      scheduleText: "Tonight 8 PM",
      prizeLabel: "Glory",
      maxSlots: 8,
      visibility: "ALL",
      credentialsUnlocked: false,
      joinedUids: [],
      ownerId: OWNER_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    ownerDb().collection("room_matches").doc("match_1").collection("secrets").doc("credentials").set({
      roomId: "445566",
      roomPassword: "9900",
      ownerId: OWNER_UID,
      updatedAt: past,
    })
  );

  const alice = memberDb(ALICE_UID);

  // Matches Kotlin query: where("visibility", "==", "ALL")
  await assertSucceeds(alice.collection("room_matches").where("visibility", "==", "ALL").get());
  // Unfiltered query must fail for non-owner
  await assertFails(alice.collection("room_matches").get());

  // Secrets blocked before joining / unlocking
  await assertFails(alice.collection("room_matches").doc("match_1").collection("secrets").doc("credentials").get());

  // Alice joins herself -> succeeds
  await assertSucceeds(
    alice.collection("room_matches").doc("match_1").update({
      joinedUids: [ALICE_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Adding someone else fails
  await assertFails(
    alice.collection("room_matches").doc("match_1").update({
      joinedUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Still locked -> secrets denied
  await assertFails(alice.collection("room_matches").doc("match_1").collection("secrets").doc("credentials").get());

  // Owner unlocks -> Alice can now read secrets!
  await assertSucceeds(
    ownerDb().collection("room_matches").doc("match_1").update({
      credentialsUnlocked: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(alice.collection("room_matches").doc("match_1").collection("secrets").doc("credentials").get());

  // Unjoined Bob still denied secrets
  await assertFails(memberDb(BOB_UID).collection("room_matches").doc("match_1").collection("secrets").doc("credentials").get());
});

test("Announcements: owner writes; members query audience == ALL only", async () => {
  const past = new Date(Date.now() - 5000);
  await assertSucceeds(
    ownerDb().collection("announcements").doc("n1").set({
      title: "Welcome",
      body: "Rules live here",
      audience: "ALL",
      pinned: true,
      authorName: "Owner",
      authorId: OWNER_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
  const alice = memberDb(ALICE_UID);
  await assertSucceeds(alice.collection("announcements").where("audience", "==", "ALL").get());
  await assertFails(alice.collection("announcements").get());
  await assertFails(
    alice.collection("announcements").doc("n2").set({
      title: "Fake",
      body: "Unauthorized",
      audience: "ALL",
      pinned: false,
      authorName: "Alice",
      authorId: ALICE_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
});
