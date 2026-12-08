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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("posts").where("authorHidden", "==", false).get());
  await assertFails(unauthDb.collection("profiles").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("aliases").doc("alice_dev").get());
  await assertFails(
    unauthDb.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      authorHidden: false,
      circle: "DAILY_CALM",
      caption: "Unauthorized",
      reactionCount: 0,
      commentCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Onboarding: alias reservation, private user PII, and public profile creation & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("aliases").doc("alice_dev").set({
      uid: ALICE_UID,
      createdAt: ts,
    })
  );

  // Bob cannot claim Alice's UID or invalid alias
  await assertFails(
    bobDb.collection("aliases").doc("BAD!ALIAS").set({
      uid: BOB_UID,
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read Alice's private PII user doc
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      alias: "alice_dev",
      displayName: "Alice",
      bio: "Quiet mornings and film cameras.",
      profileHidden: false,
      tagPermission: "EVERYONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob can read Alice's public profile when profileHidden == false
  await assertSucceeds(bobDb.collection("profiles").doc(ALICE_UID).get());

  // Bob cannot modify Alice's profile
  await assertFails(
    bobDb.collection("profiles").doc(ALICE_UID).update({
      bio: "Hijacked bio",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice hides her profile -> Bob can no longer get or list it
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      profileHidden: true,
      tagPermission: "NOBODY",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("profiles").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("profiles").doc(ALICE_UID).get());
});

test("Posts: Kotlin create, @DocumentId guard, chronological feed query, reactions, comments, and reports", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Mirror Kotlin createPost payload (no "id" field)
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      authorHidden: false,
      circle: "PHOTOGRAPHY",
      caption: "Golden hour through the window.",
      reactionCount: 0,
      commentCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject ghost field & @DocumentId "id" field
  await assertFails(
    aliceDb.collection("posts").doc("post_2").set({
      id: "post_2",
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      authorHidden: false,
      circle: "PHOTOGRAPHY",
      caption: "Should fail",
      reactionCount: 0,
      commentCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("posts").doc("post_3").set({
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      authorHidden: false,
      circle: "DAILY_CALM",
      caption: "Future post",
      reactionCount: 0,
      commentCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Unfiltered posts list query must fail; aligned query succeeds
  await assertFails(bobDb.collection("posts").get());
  await assertSucceeds(bobDb.collection("posts").where("authorHidden", "==", false).get());
  await assertSucceeds(aliceDb.collection("posts").where("authorId", "==", ALICE_UID).get());

  // Bob reacts to post_1 (atomic +1 reactionCount, reaction doc, likedPosts index, alert)
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("reactions").doc(BOB_UID).set({
      uid: BOB_UID,
      alias: "bob_reads",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("likedPosts").doc("post_1").set({
      postId: "post_1",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      reactionCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Bob cannot jump reactionCount by +10
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      reactionCount: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob adds a comment and sends alert to Alice
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      postAuthorId: ALICE_UID,
      postHidden: false,
      authorId: BOB_UID,
      authorAlias: "bob_reads",
      body: "Love the light here.",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      commentCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("alerts").doc("a_1").set({
      recipientUid: ALICE_UID,
      actorUid: BOB_UID,
      actorAlias: "bob_reads",
      type: "COMMENT",
      postId: "post_1",
      postPreview: "Golden hour through the window.",
      commentPreview: "Love the light here.",
      read: false,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read Alice's alerts; Alice can read & mark read
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("a_1").update({ read: true })
  );

  // Bob queries comments aligned with rules
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").where("postHidden", "==", false).get()
  );

  // Bob can delete his own comment and decrement commentCount by 1, but cannot set negative commentCount
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      commentCount: -1,
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").doc("c_1").delete()
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      commentCount: 0,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Bob reports post_1, can list his own reports, cannot read Alice's reports
  await assertSucceeds(
    bobDb.collection("reports").doc("rep_1").set({
      reporterId: BOB_UID,
      targetPostId: "post_1",
      targetAuthorId: ALICE_UID,
      reason: "Spam or off-topic",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("reports").where("reporterId", "==", BOB_UID).get()
  );
  await assertFails(
    aliceDb.collection("reports").where("reporterId", "==", BOB_UID).get()
  );
  await assertFails(aliceDb.collection("reports").doc("rep_1").get());

  // Bob blocks Alice; Alice cannot read Bob's blocklist
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("blocks").doc(ALICE_UID).set({
      blockedUid: ALICE_UID,
      blockedAlias: "alice_dev",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("blocks").get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("blocks").get());

  // Bob bookmarks post_1 and creates a scheduled post; Alice cannot read or modify them
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("savedPosts").doc("post_1").set({
      postId: "post_1",
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      circle: "PHOTOGRAPHY",
      captionPreview: "Golden hour through the window.",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("savedPosts").get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("savedPosts").get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("savedPosts").doc("post_1").delete());

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("scheduledPosts").doc("sched_1").set({
      authorId: BOB_UID,
      authorAlias: "bob_reads",
      authorHidden: false,
      circle: "DAILY_CALM",
      caption: "Morning reflection queued for tomorrow.",
      scheduledFor: new Date(Date.now() + 3600_000),
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("scheduledPosts").get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("scheduledPosts").get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("scheduledPosts").doc("sched_1").delete());
});

test("Connections & Activity Log: public follow, private follow requests, mention/follow alerts, and audit isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      alias: "alice_dev",
      displayName: "Alice",
      bio: "Private sanctuary",
      profileHidden: false,
      privateAccount: true,
      tagPermission: "EVERYONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("profiles").doc(BOB_UID).set({
      uid: BOB_UID,
      alias: "bob_reads",
      displayName: "Bob",
      bio: "Public reader",
      profileHidden: false,
      privateAccount: false,
      tagPermission: "EVERYONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice can follow public Bob directly
  await assertSucceeds(
    aliceDb.collection("users").doc(BOB_UID).collection("followers").doc(ALICE_UID).set({
      uid: ALICE_UID,
      alias: "alice_dev",
      displayName: "Alice",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("following").doc(BOB_UID).set({
      uid: BOB_UID,
      alias: "bob_reads",
      displayName: "Bob",
      createdAt: ts,
    })
  );

  // Bob CANNOT directly force-follow private Alice without approval
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("followers").doc(BOB_UID).set({
      uid: BOB_UID,
      alias: "bob_reads",
      displayName: "Bob",
      createdAt: ts,
    })
  );

  // Bob sends a follow request to private Alice + outgoing index + alert
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("followRequests").doc(BOB_UID).set({
      uid: BOB_UID,
      alias: "bob_reads",
      displayName: "Bob",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("outgoingFollowRequests").doc(ALICE_UID).set({
      uid: ALICE_UID,
      alias: "alice_dev",
      displayName: "Alice",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("alerts").doc("req_alert_1").set({
      recipientUid: ALICE_UID,
      actorUid: BOB_UID,
      actorAlias: "bob_reads",
      type: "FOLLOW_REQUEST",
      postId: "",
      postPreview: "Requested to follow you",
      read: false,
      createdAt: ts,
    })
  );

  // Bob cannot list Alice's incoming followRequests
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("followRequests").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("followRequests").get());

  // Alice accepts Bob's follow request
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("followers").doc(BOB_UID).set({
      uid: BOB_UID,
      alias: "bob_reads",
      displayName: "Bob",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(BOB_UID).collection("following").doc(ALICE_UID).set({
      uid: ALICE_UID,
      alias: "alice_dev",
      displayName: "Alice",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("followRequests").doc(BOB_UID).delete()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(BOB_UID).collection("outgoingFollowRequests").doc(ALICE_UID).delete()
  );

  // Activity log is strictly owner-only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activityLog").doc("act_1").set({
      userId: ALICE_UID,
      actionType: "FOLLOW_REQUEST_ACCEPTED",
      summary: "Accepted follow request from @bob_reads",
      targetId: BOB_UID,
      targetAlias: "bob_reads",
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("activityLog").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("activityLog").get());
});

test("Muted Keywords, Auto-Archive, Pinned/Drafts, Close Friends, Stories, and Direct Messages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const ts = new Date(Date.now() - 3000);
  const expiresAt = new Date(Date.now() + 24 * 3600 * 1000);

  // Alice mutedKeywords: owner-only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mutedKeywords").doc("kw_spoilers").set({
      keyword: "spoilers",
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("mutedKeywords").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("mutedKeywords").get());

  // Alice drafts: owner-only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("drafts").doc("draft_1").set({
      authorId: ALICE_UID,
      circle: "DAILY_CALM",
      caption: "Quiet sunset note #calm",
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("drafts").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("drafts").get());

  // Alice closeFriends: owner-only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("closeFriends").doc(BOB_UID).set({
      uid: BOB_UID,
      alias: "bob_reads",
      displayName: "Bob",
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("closeFriends").get());

  // Auto-archive policy + post archive/pin owner rules
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      alias: "alice_dev",
      displayName: "Alice",
      bio: "Bio",
      profileHidden: false,
      privateAccount: false,
      autoArchivePolicy: "DAYS_30",
      tagPermission: "EVERYONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_pin").set({
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      authorHidden: false,
      circle: "DAILY_CALM",
      caption: "Pinned reflection #haven",
      archived: false,
      pinned: true,
      reactionCount: 0,
      commentCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_pin").update({
      archived: true,
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("posts").doc("post_pin").update({
      archived: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Stories: PUBLIC readable by all signed-in users; CLOSE_FRIENDS restricted to allowedViewerIds
  await assertSucceeds(
    aliceDb.collection("stories").doc("story_pub").set({
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      authorHidden: false,
      noteText: "Morning tea outside",
      audience: "PUBLIC",
      createdAt: ts,
      expiresAt,
    })
  );
  await assertSucceeds(
    aliceDb.collection("stories").doc("story_cf").set({
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      authorHidden: false,
      noteText: "For close friends only",
      audience: "CLOSE_FRIENDS",
      allowedViewerIds: [ALICE_UID, BOB_UID],
      createdAt: ts,
      expiresAt,
    })
  );
  await assertSucceeds(
    bobDb.collection("stories").where("authorHidden", "==", false).where("audience", "==", "PUBLIC").get()
  );
  await assertSucceeds(
    bobDb.collection("stories").where("authorHidden", "==", false).where("allowedViewerIds", "array-contains", BOB_UID).get()
  );
  await assertFails(charlieDb.collection("stories").doc("story_cf").get());

  // Conversations & Direct Messages: strictly participant-isolated
  const convId = `${ALICE_UID}_${BOB_UID}`;
  await assertSucceeds(
    aliceDb.collection("conversations").doc(convId).set({
      participantIds: [ALICE_UID, BOB_UID],
      participantAliases: { [ALICE_UID]: "alice_dev", [BOB_UID]: "bob_reads" },
      lastMessageText: "Hey Bob!",
      lastMessageSenderId: ALICE_UID,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("conversations").doc(convId).collection("messages").doc("msg_1").set({
      conversationId: convId,
      participantIds: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderAlias: "alice_dev",
      body: "Hey Bob!",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("conversations").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc(convId).collection("messages").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertFails(charlieDb.collection("conversations").doc(convId).get());
  await assertFails(
    charlieDb.collection("conversations").doc(convId).collection("messages").doc("msg_1").get()
  );
});

test("Creator Catalog, Carousels, Polls, Comment Locks, Saved Collections, Communities, and Upgraded Chat", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const ts = new Date(Date.now() - 3000);

  // Alice sets Business/Creator profile and adds a catalog item
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      alias: "alice_dev",
      displayName: "Alice Studio",
      bio: "Independent ceramicist.",
      profileHidden: false,
      tagPermission: "EVERYONE",
      accountType: "CREATOR",
      categoryLabel: "Ceramics",
      contactEmail: "hello@alicestudio.example",
      websiteUrl: "https://alicestudio.example",
      locationCity: "Kyoto",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).collection("catalog").doc("item_1").set({
      ownerId: ALICE_UID,
      title: "Stoneware Matcha Bowl",
      description: "Wheel-thrown matte stoneware.",
      priceLabel: "$48",
      category: "Ceramics",
      inStock: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("profiles").doc(ALICE_UID).collection("catalog").get());
  await assertFails(
    bobDb.collection("profiles").doc(ALICE_UID).collection("catalog").doc("item_2").set({
      ownerId: ALICE_UID,
      title: "Hijack",
      description: "No",
      priceLabel: "$0",
      category: "None",
      inStock: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Post with carousel images, poll, location, product tag, and commentsDisabled = true
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_poll").set({
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      authorHidden: false,
      circle: "MAKERS",
      caption: "Which glaze should we fire next? #ceramics",
      imagesBase64: ["aW1hZ2Ux", "aW1hZ2Uy"],
      locationLabel: "Kyoto Kiln",
      pollQuestion: "Glaze finish?",
      pollOptions: ["Ash Matte", "Charcoal Satin"],
      pollVotes: { "0": 0, "1": 0 },
      commentsDisabled: true,
      productTagTitle: "Stoneware Matcha Bowl",
      productTagPrice: "$48",
      reactionCount: 0,
      commentCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot comment when commentsDisabled == true
  await assertFails(
    bobDb.collection("posts").doc("post_poll").collection("comments").doc("c_locked").set({
      postId: "post_poll",
      postAuthorId: ALICE_UID,
      postHidden: false,
      authorId: BOB_UID,
      authorAlias: "bob_reads",
      body: "Trying to bypass comment lock",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Bob votes on poll option 0
  await assertSucceeds(
    bobDb.collection("posts").doc("post_poll").collection("pollVotes").doc(BOB_UID).set({
      uid: BOB_UID,
      optionIndex: 0,
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_poll").update({
      pollVotes: { "0": 1, "1": 0 },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Saved Collections (owner-only)
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("savedCollections").doc("col_1").set({
      name: "Ceramic Inspiration",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("savedPosts").doc("post_poll").set({
      postId: "post_poll",
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      circle: "MAKERS",
      captionPreview: "Which glaze should we fire next?",
      collectionId: "col_1",
      collectionName: "Ceramic Inspiration",
      createdAt: ts,
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("savedCollections").get());

  // Communities: Broadcast Channel (only owner posts) & Group (joined members post)
  await assertSucceeds(
    aliceDb.collection("communities").doc("chan_1").set({
      name: "Alice Kiln Dispatch",
      description: "Weekly firing announcements",
      type: "BROADCAST_CHANNEL",
      circle: "MAKERS",
      ownerId: ALICE_UID,
      ownerAlias: "alice_dev",
      memberIds: [ALICE_UID],
      memberCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Bob joins chan_1
  await assertSucceeds(
    bobDb.collection("communities").doc("chan_1").update({
      memberIds: [ALICE_UID, BOB_UID],
      memberCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Bob CANNOT post updates in BROADCAST_CHANNEL
  await assertFails(
    bobDb.collection("communities").doc("chan_1").collection("updates").doc("u_bob").set({
      communityId: "chan_1",
      authorId: BOB_UID,
      authorAlias: "bob_reads",
      body: "Unauthorized broadcast",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  // Alice CAN post in her BROADCAST_CHANNEL
  await assertSucceeds(
    aliceDb.collection("communities").doc("chan_1").collection("updates").doc("u_alice").set({
      communityId: "chan_1",
      authorId: ALICE_UID,
      authorAlias: "alice_dev",
      title: "Kiln Opening",
      body: "New batch opens Sunday.",
      isQuestion: false,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Group Community: joined members CAN post
  await assertSucceeds(
    aliceDb.collection("communities").doc("grp_1").set({
      name: "Slow Tea Circle",
      description: "Quiet afternoon tea chats",
      type: "GROUP",
      circle: "DAILY_CALM",
      ownerId: ALICE_UID,
      ownerAlias: "alice_dev",
      memberIds: [ALICE_UID],
      memberCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("communities").doc("grp_1").update({
      memberIds: [ALICE_UID, BOB_UID],
      memberCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("communities").doc("grp_1").collection("updates").doc("u_grp_1").set({
      communityId: "grp_1",
      authorId: BOB_UID,
      authorAlias: "bob_reads",
      body: "Brewing roasted oolong today!",
      isQuestion: true,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Group Chat (3 participants), Voice Note, Reactions, and Disappearing Timer
  const grpChatId = "grp_chat_1";
  await assertSucceeds(
    aliceDb.collection("conversations").doc(grpChatId).set({
      participantIds: [ALICE_UID, BOB_UID, "charlie_789"],
      participantAliases: {
        [ALICE_UID]: "alice_dev",
        [BOB_UID]: "bob_reads",
        charlie_789: "charlie_k",
      },
      isGroup: true,
      groupName: "Weekend Walkers",
      disappearingHours: 24,
      lastMessageText: "Voice note (0:06)",
      lastMessageSenderId: ALICE_UID,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("conversations").doc(grpChatId).collection("messages").doc("msg_v1").set({
      conversationId: grpChatId,
      participantIds: [ALICE_UID, BOB_UID, "charlie_789"],
      senderId: ALICE_UID,
      senderAlias: "alice_dev",
      body: "Voice note (0:06)",
      audioBase64: "AAAA",
      audioDurationSec: 6,
      expiresAt: new Date(Date.now() + 24 * 3600 * 1000),
      createdAt: ts,
    })
  );
  // Charlie (participant) can react to Alice's voice note
  await assertSucceeds(
    charlieDb.collection("conversations").doc(grpChatId).collection("messages").doc("msg_v1").update({
      reactions: { charlie_789: "🤍" },
    })
  );
});

