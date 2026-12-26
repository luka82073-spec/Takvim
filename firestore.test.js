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

test("Unauthenticated user: denied access to all user collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).collection("reminders").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("gameProgress").doc("2026-12-26").set({
    userId: ALICE_UID,
    dateKey: "2026-12-26",
    riddleSolved: true,
    puzzleSolved: false,
    taskCompleted: false,
    createdAt: past,
    updatedAt: past,
  }));
});

test("CalendarSettings: owner create, partial update, cross-user & ghost field denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences");
  await assertSucceeds(ref.set({
    userId: ALICE_UID,
    calendarMode: "TEAR_OFF",
    paperTheme: "CLASSIC_CREAM",
    accentKey: "CRIMSON",
    fontStyle: "SERIF",
    showClockSeconds: true,
    showDailyQuote: true,
    showMoonPhase: true,
    showWeekNumber: true,
    hapticEnabled: true,
    morningGameEnabled: true,
    morningGameHour: 9,
    morningGameMinute: 0,
    eveningTaskEnabled: true,
    eveningTaskHour: 20,
    eveningTaskMinute: 30,
    totalPoints: 0,
    currentStreak: 0,
    lastCompletedDateKey: "",
    createdAt: created,
    updatedAt: created,
  }));

  await assertSucceeds(ref.update({
    calendarMode: "MONTHLY",
    accentKey: "COBALT",
    paperTheme: "WINTER_FESTIVE",
    unlockedThemes: ["WINTER_FESTIVE"],
    holidayCompletedIds: ["christmas_newyear"],
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Immutable createdAt mutation rejected
  await assertFails(ref.update({
    createdAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Invalid enum rejected
  await assertFails(ref.update({
    paperTheme: "NEON_INVALID",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Ghost field rejected
  await assertFails(ref.update({
    isAdmin: true,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").update({
    calendarMode: "MONTHLY",
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Reminders: owner CRUD, list empty, validation bounds, and future timestamp rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Empty subcollection list succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("reminders").get());

  const remRef = aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_1");
  await assertSucceeds(remRef.set({
    userId: ALICE_UID,
    title: "Sabah Çayı ve Bilmece",
    note: "Takvim yaprağını koparmayı unutma",
    category: "GAME",
    dateKey: "2026-12-26",
    hour: 9,
    minute: 15,
    repeatType: "DAILY",
    repeatDays: [1, 2, 3, 4, 5],
    enabled: true,
    notifySound: true,
    completedDates: [],
    createdAt: created,
    updatedAt: created,
  }));

  await assertSucceeds(remRef.update({
    enabled: false,
    completedDates: ["2026-12-26"],
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Future timestamp rejected
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_future").set({
    userId: ALICE_UID,
    title: "Future TS",
    category: "GENERAL",
    hour: 10,
    minute: 0,
    repeatType: "ONCE",
    enabled: true,
    createdAt: new Date(Date.now() + 60000),
    updatedAt: new Date(Date.now() + 60000),
  }));

  // Invalid hour rejected
  await assertFails(remRef.update({
    hour: 25,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // @DocumentId `id` inside body rejected
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_2").set({
    id: "rem_2",
    userId: ALICE_UID,
    title: "Bad ID key",
    category: "GENERAL",
    hour: 8,
    minute: 0,
    repeatType: "ONCE",
    enabled: true,
    createdAt: created,
    updatedAt: created,
  }));

  // Cross-user list denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reminders").get());
  await assertSucceeds(remRef.delete());
});

test("GameProgress & DailyNotes: dateKey path parity and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const gpRef = aliceDb.collection("users").doc(ALICE_UID).collection("gameProgress").doc("2026-12-26");
  await assertSucceeds(gpRef.set({
    userId: ALICE_UID,
    dateKey: "2026-12-26",
    riddleSolved: true,
    riddleHintsUsed: 1,
    puzzleSolved: false,
    taskCompleted: false,
    taskNote: "",
    pointsEarned: 20,
    createdAt: created,
    updatedAt: created,
  }));

  await assertSucceeds(gpRef.update({
    puzzleSolved: true,
    pointsEarned: 50,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Mismatched dateKey rejected
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("gameProgress").doc("2026-12-27").set({
    userId: ALICE_UID,
    dateKey: "2026-12-26",
    riddleSolved: true,
    puzzleSolved: false,
    taskCompleted: false,
    createdAt: created,
    updatedAt: created,
  }));

  const noteRef = aliceDb.collection("users").doc(ALICE_UID).collection("dailyNotes").doc("2026-12-26");
  await assertSucceeds(noteRef.set({
    userId: ALICE_UID,
    dateKey: "2026-12-26",
    content: "Güzel bir kış sabahı.",
    mood: "CALM",
    createdAt: created,
    updatedAt: created,
  }));

  await assertSucceeds(noteRef.update({
    content: "Akşam çay ile günü bitirdim.",
    mood: "HAPPY",
    penMark: "CIRCLE",
    penInk: "ROYAL_BLUE",
    updatedAt: new Date(Date.now() - 1000),
  }));

  await assertFails(noteRef.update({
    penMark: "INVALID_STROKE",
    updatedAt: new Date(Date.now() - 1000),
  }));

  await assertFails(noteRef.update({
    penInk: "NEON_PINK",
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("DeskInk: owner freehand ink save/update, monthKey parity, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const inkRef = aliceDb.collection("users").doc(ALICE_UID).collection("deskInk").doc("2026-12");
  await assertSucceeds(inkRef.set({
    userId: ALICE_UID,
    monthKey: "2026-12",
    inkData: "R|M|0.120,0.340;0.145,0.355;0.180,0.360",
    createdAt: created,
    updatedAt: created,
  }));

  await assertSucceeds(inkRef.update({
    inkData: "R|M|0.120,0.340;0.145,0.355\nC|F|0.500,0.500;0.540,0.510",
    updatedAt: new Date(Date.now() - 1000),
  }));

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("deskInk").doc("2026-12").get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("deskInk").doc("2026-11").set({
    userId: ALICE_UID,
    monthKey: "2026-12",
    inkData: "",
    createdAt: created,
    updatedAt: created,
  }));
});
