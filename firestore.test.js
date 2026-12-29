const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_fitness_01";
const BOB = "bob_fitness_02";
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

const pastDate = () => new Date(Date.now() - 5000);
const futureDate = () => new Date(Date.now() + 60000);

test("Unauthenticated users cannot read or write any subcollection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection(`users/${ALICE}/routines`).get());
  await assertFails(db.doc(`users/${ALICE}/profile/main`).get());
  await assertFails(
    db.doc(`users/${ALICE}/dailyStats/2026-12-29`).set({
      dateKey: "2026-12-29",
      waterMl: 500,
      steps: 1000,
      sleepHours: 7.5,
      fatigueRating: 2,
      sorenessRating: 2,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Cross-user reads and writes are denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const now = pastDate();
    await db.doc(`users/${BOB}/profile/main`).set({
      name: "Bob",
      weightUnit: "KG",
      dailyCaloriesTarget: 2400,
      proteinTargetG: 160,
      carbsTargetG: 260,
      fatTargetG: 70,
      waterTargetMl: 3000,
      stepTarget: 10000,
      createdAt: now,
      updatedAt: now,
    });
  });
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  await assertFails(aliceDb.doc(`users/${BOB}/profile/main`).get());
  await assertFails(aliceDb.collection(`users/${BOB}/workoutLogs`).get());
  await assertFails(
    aliceDb.doc(`users/${BOB}/profile/main`).update({ name: "Hijack", updatedAt: pastDate() })
  );
});

test("Profile create/update with Kotlin payload succeeds; shadow keys and bad timestamps fail", async () => {
  const db = testEnv.authenticatedContext(ALICE).firestore();
  const created = pastDate();
  await assertSucceeds(
    db.doc(`users/${ALICE}/profile/main`).set({
      name: "Alex",
      email: "alex@example.com",
      weightUnit: "KG",
      dailyCaloriesTarget: 2500,
      proteinTargetG: 160,
      carbsTargetG: 280,
      fatTargetG: 75,
      waterTargetMl: 3000,
      stepTarget: 10000,
      darkTheme: true,
      dynamicReflections: true,
      reducedMotion: false,
      restAutoStart: true,
      restSound: true,
      restVibration: true,
      defaultRestSec: 90,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    db.doc(`users/${ALICE}/profile/main`).update({
      dailyCaloriesTarget: 2700,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject future timestamp
  await assertFails(
    db.doc(`users/${ALICE}/profile/main`).update({
      dailyCaloriesTarget: 2600,
      updatedAt: futureDate(),
    })
  );
  // Reject shadow field
  await assertFails(
    db.doc(`users/${ALICE}/profile/main`).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject mutated createdAt
  await assertFails(
    db.doc(`users/${ALICE}/profile/main`).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Workout routine & WorkoutLog create, update, and list match Kotlin payloads", async () => {
  const db = testEnv.authenticatedContext(ALICE).firestore();
  const ts = pastDate();
  await assertSucceeds(
    db.doc(`users/${ALICE}/routines/day_1`).set({
      dayNumber: 1,
      name: "Back & Biceps",
      focus: "Pull Strength & Volume",
      restDay: false,
      sortOrder: 1,
      exercises: [
        { id: "ex_lat_pd", name: "Lat Pulldown", muscleGroup: "Back", targetSets: 3, targetReps: "8-12", trackingType: "WEIGHTED", notes: "" },
      ],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(db.collection(`users/${ALICE}/routines`).get());

  await assertSucceeds(
    db.doc(`users/${ALICE}/workoutLogs/2026-12-29`).set({
      dateKey: "2026-12-29",
      routineId: "day_1",
      routineName: "Back & Biceps",
      dayNumber: 1,
      status: "PARTIAL",
      durationSec: 1200,
      activeCaloriesEst: 185.5,
      totalVolumeKg: 1440.0,
      totalSets: 3,
      completedSets: 2,
      completedExercises: 0,
      totalExercises: 1,
      notes: "Felt strong",
      exercises: [
        {
          id: "ex_lat_pd",
          name: "Lat Pulldown",
          muscleGroup: "Back",
          trackingType: "WEIGHTED",
          notes: "",
          sets: [
            { setNumber: 1, weightKg: 60.0, addedWeightKg: 0.0, assistanceKg: 0.0, reps: 12, completed: true, prevWeightKg: 57.5, prevReps: 12, personalRecord: false },
          ],
        },
      ],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Reject invalid dateKey mismatch
  await assertFails(
    db.doc(`users/${ALICE}/workoutLogs/2026-12-30`).set({
      dateKey: "2026-12-29",
      routineId: "day_1",
      routineName: "Back & Biceps",
      dayNumber: 1,
      status: "PARTIAL",
      durationSec: 600,
      activeCaloriesEst: 100,
      totalVolumeKg: 500,
      totalSets: 1,
      completedSets: 1,
      completedExercises: 1,
      totalExercises: 1,
      exercises: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Reject extra @DocumentId 'id' field
  await assertFails(
    db.doc(`users/${ALICE}/routines/day_2`).set({
      id: "day_2",
      dayNumber: 2,
      name: "Chest",
      focus: "Push",
      restDay: false,
      sortOrder: 2,
      exercises: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("FoodEntry, ActivityEntry, DailyStat, Measurement, PR, CustomFood rules pass valid payloads", async () => {
  const db = testEnv.authenticatedContext(ALICE).firestore();
  const ts = pastDate();

  await assertSucceeds(
    db.doc(`users/${ALICE}/foodLogs/food_1`).set({
      dateKey: "2026-12-29",
      mealType: "BREAKFAST",
      foodName: "Oats & Whey",
      servingGrams: 110,
      quantity: 1,
      calories: 430,
      proteinG: 32,
      carbsG: 54,
      fatG: 8,
      fibreG: 7,
      sourceType: "VERIFIED",
      favorite: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.doc(`users/${ALICE}/activityLogs/act_1`).set({
      dateKey: "2026-12-29",
      activityType: "WALKING",
      title: "Morning Walk",
      durationMin: 35,
      intensity: "MODERATE",
      caloriesEst: 160,
      stepsAdded: 3500,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.doc(`users/${ALICE}/dailyStats/2026-12-29`).set({
      dateKey: "2026-12-29",
      waterMl: 1750,
      steps: 6800,
      sleepHours: 7.5,
      fatigueRating: 2,
      sorenessRating: 3,
      restingHrBpm: 58,
      hrvMs: 64,
      notes: "Good recovery",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.doc(`users/${ALICE}/measurements/2026-12-29`).set({
      dateKey: "2026-12-29",
      weightKg: 76.4,
      bodyFatPct: 14.5,
      chestCm: 102,
      waistCm: 80,
      armsCm: 38.5,
      forearmsCm: 30,
      shouldersCm: 118,
      thighsCm: 59,
      calvesCm: 38,
      notes: "Morning fasted",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.doc(`users/${ALICE}/personalRecords/flat_bench_press`).set({
      exerciseKey: "flat_bench_press",
      exerciseName: "Flat Bench Press",
      muscleGroup: "Chest",
      bestWeightKg: 85.0,
      bestReps: 8,
      bestVolumeKg: 2040.0,
      estimated1RmKg: 107.6,
      dateKey: "2026-12-29",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.doc(`users/${ALICE}/customFoods/cf_1`).set({
      name: "Homemade Paneer Wrap",
      category: "Custom",
      caloriesPer100g: 245,
      proteinPer100g: 14,
      carbsPer100g: 22,
      fatPer100g: 11,
      fibrePer100g: 3,
      defaultServingG: 180,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
