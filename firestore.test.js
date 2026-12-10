const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_A = "student_alice_101";
const STUDENT_B = "student_bob_202";
const TEACHER_UID = "teacher_sharma_999";
const ADMIN_EMAIL = "buildolive4@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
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

function adminContext() {
  return testEnv.authenticatedContext(TEACHER_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(STUDENT_A).get());
  await assertFails(unauth.collection("subjects").where("studentUids", "array-contains", STUDENT_A).get());
  await assertFails(unauth.collection("lectures").where("studentUids", "array-contains", STUDENT_A).get());
  await assertFails(unauth.collection("users").doc(STUDENT_A).collection("attendance").get());
  await assertFails(unauth.collection("users").doc(STUDENT_A).collection("results").get());
});

test("Student profile: owner can create & update permitted fields, blocked from role/studentCode escalation and cross-user PII", async () => {
  const studentA = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B).firestore();
  const now = pastDate(5000);

  // Valid create (mirrors Kotlin StudentProfileRepository.ensureStudentProfile)
  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).set({
      userId: STUDENT_A,
      displayName: "Aarav Verma",
      studentCode: "SC-2026-041",
      email: "aarav@campus.edu",
      course: "BHMS",
      semester: "Semester 3",
      collegeName: "National Homoeopathic Medical College",
      role: "student",
      notifyLectures: true,
      notifyHomework: true,
      notifyExams: true,
      notifyAnnouncements: true,
      privacyShowActivity: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Role escalation on create must fail
  await assertFails(
    studentB.collection("users").doc(STUDENT_B).set({
      userId: STUDENT_B,
      displayName: "Hacker",
      studentCode: "SC-999",
      email: "hacker@campus.edu",
      course: "BHMS",
      semester: "Semester 1",
      collegeName: "College",
      role: "teacher",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Permitted profile update succeeds
  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).update({
      displayName: "Aarav K. Verma",
      phone: "+91 98765 43210",
      notifyHomework: false,
      updatedAt: pastDate(1000),
    })
  );

  // Role escalation on update must fail
  await assertFails(
    studentA.collection("users").doc(STUDENT_A).update({
      role: "teacher",
      updatedAt: pastDate(500),
    })
  );

  // Shadow field injection must fail
  await assertFails(
    studentA.collection("users").doc(STUDENT_A).update({
      isVerifiedAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Cross-user PII read & list must fail
  await assertFails(studentB.collection("users").doc(STUDENT_A).get());
  await assertFails(studentB.collection("users").get());
});

test("Email spoofing with email_verified=false cannot gain teacher/admin access", async () => {
  const spoofed = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const now = pastDate(2000);

  await assertFails(
    spoofed.collection("users").doc(STUDENT_A).collection("attendance").doc("2026-12-09").set({
      dateIso: "2026-12-09",
      monthKey: "2026-12",
      dayOfMonth: 9,
      status: "PRESENT",
      markedBy: "Spoof",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Students have strictly READ-ONLY access to attendance, results, and improvementPlans", async () => {
  const teacher = adminContext().firestore();
  const studentA = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B).firestore();
  const now = pastDate(5000);

  // Teacher seeds attendance, result, improvementPlan for Student A
  await assertSucceeds(
    teacher.collection("users").doc(STUDENT_A).collection("attendance").doc("2026-12-09").set({
      dateIso: "2026-12-09",
      monthKey: "2026-12",
      dayOfMonth: 9,
      status: "PRESENT",
      subjectId: "anatomy",
      subjectName: "Anatomy",
      markedBy: "Dr. R. Sharma",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacher.collection("users").doc(STUDENT_A).collection("results").doc("res_anat_ch1").set({
      examId: "exam_midterm_1",
      examTitle: "Mid-Term Anatomy Assessment",
      subjectId: "anatomy",
      subjectName: "Anatomy",
      chapterNumber: 1,
      chapterTitle: "General Anatomy",
      marksObtained: 8,
      maxMarks: 10,
      previousMarksPercent: 72,
      examDateLabel: "04 Dec 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacher.collection("users").doc(STUDENT_A).collection("improvementPlans").doc("plan_anat").set({
      subjectId: "anatomy",
      subjectName: "Anatomy",
      focusChapters: ["Upper Limb", "Thorax", "Abdomen"],
      teacherMessage: "Focus more on diagrams and practice important anatomical questions regularly.",
      suggestedActivities: ["Draw brachial plexus diagram daily", "Solve 15 past upper limb MCQs"],
      targetScorePercent: 88,
      currentScorePercent: 74,
      priority: "HIGH",
      teacherName: "Dr. R. Sharma",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student A can read own records
  await assertSucceeds(studentA.collection("users").doc(STUDENT_A).collection("attendance").get());
  await assertSucceeds(studentA.collection("users").doc(STUDENT_A).collection("results").get());
  await assertSucceeds(studentA.collection("users").doc(STUDENT_A).collection("improvementPlans").get());

  // Student A CANNOT create, update, or delete attendance, results, or improvementPlans
  await assertFails(
    studentA.collection("users").doc(STUDENT_A).collection("attendance").doc("2026-12-09").update({
      status: "PRESENT",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    studentA.collection("users").doc(STUDENT_A).collection("results").doc("res_anat_ch1").update({
      marksObtained: 10,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    studentA.collection("users").doc(STUDENT_A).collection("improvementPlans").doc("plan_anat").delete()
  );

  // Student B cannot read Student A's records
  await assertFails(studentB.collection("users").doc(STUDENT_A).collection("attendance").get());
  await assertFails(studentB.collection("users").doc(STUDENT_A).collection("results").get());
  await assertFails(studentB.collection("users").doc(STUDENT_A).collection("improvementPlans").get());
});

test("Shared campus collections: enrolled student filtered queries succeed; unfiltered & writes fail", async () => {
  const teacher = adminContext().firestore();
  const studentA = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B).firestore();
  const now = pastDate(5000);

  await assertSucceeds(
    teacher.collection("subjects").doc("anatomy").set({
      teacherId: TEACHER_UID,
      studentUids: [STUDENT_A],
      name: "Anatomy",
      code: "ANAT-201",
      description: "Human gross anatomy, osteology, and clinical correlations.",
      teacherName: "Dr. R. Sharma",
      accentHex: "#00E5FF",
      chapterCount: 8,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacher.collection("lectures").doc("lec_anat_1").set({
      teacherId: TEACHER_UID,
      studentUids: [STUDENT_A],
      subjectId: "anatomy",
      subjectName: "Anatomy",
      chapterNumber: 1,
      chapterTitle: "General Anatomy",
      title: "Introduction to Anatomical Planes & Terminology",
      youtubeVideoId: "uBGl2BujkPQ",
      durationLabel: "18:40",
      durationSeconds: 1120,
      teacherName: "Dr. R. Sharma",
      uploadedDateLabel: "05 Dec 2026",
      orderIndex: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacher.collection("materials").doc("mat_anat_1").set({
      teacherId: TEACHER_UID,
      studentUids: [STUDENT_A],
      subjectId: "anatomy",
      subjectName: "Anatomy",
      chapterNumber: 1,
      chapterTitle: "General Anatomy",
      title: "General Anatomy Illustrated PDF Notes",
      category: "PDF_NOTES",
      driveUrl: "https://drive.google.com/file/d/1exampleAnatomyNotes/view",
      fileSizeLabel: "4.2 MB",
      allowDownload: true,
      teacherName: "Dr. R. Sharma",
      uploadedDateLabel: "05 Dec 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacher.collection("homework").doc("hw_anat_1").set({
      teacherId: TEACHER_UID,
      studentUids: [STUDENT_A],
      subjectId: "anatomy",
      subjectName: "Anatomy",
      title: "Brachial Plexus & Upper Limb Clinical Questions",
      questions: ["Draw and label the roots, trunks, divisions, and cords of the brachial plexus."],
      assignedDateLabel: "07 Dec 2026",
      deadlineLabel: "14 Dec 2026",
      deadlineEpochMs: Date.now() + 86400000 * 5,
      teacherName: "Dr. R. Sharma",
      submissionEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacher.collection("exams").doc("exam_anat_1").set({
      teacherId: TEACHER_UID,
      studentUids: [STUDENT_A],
      subjectId: "anatomy",
      subjectName: "Anatomy",
      title: "Anatomy Internal Assessment - II",
      dateLabel: "15 Dec 2026",
      startTimeLabel: "10:00 AM",
      durationMinutes: 60,
      instructions: "Ensure stable internet. Do not switch tabs during active assessment.",
      examUrl: "https://forms.gle/smartcampus-anatomy-exam",
      status: "ACTIVE",
      teacherName: "Dr. R. Sharma",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacher.collection("announcements").doc("ann_1").set({
      teacherId: TEACHER_UID,
      studentUids: [STUDENT_A],
      title: "Winter Practical Viva Schedule Released",
      body: "Anatomy and Physiology practical viva examinations begin on 18 December.",
      category: "EXAM",
      authorName: "Academic Dean Office",
      dateLabel: "09 Dec 2026",
      pinned: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Enrolled Student A filtered queries succeed (matching Kotlin repository queries)
  await assertSucceeds(studentA.collection("subjects").where("studentUids", "array-contains", STUDENT_A).get());
  await assertSucceeds(studentA.collection("lectures").where("studentUids", "array-contains", STUDENT_A).get());
  await assertSucceeds(studentA.collection("materials").where("studentUids", "array-contains", STUDENT_A).get());
  await assertSucceeds(studentA.collection("homework").where("studentUids", "array-contains", STUDENT_A).get());
  await assertSucceeds(studentA.collection("exams").where("studentUids", "array-contains", STUDENT_A).get());
  await assertSucceeds(studentA.collection("announcements").where("studentUids", "array-contains", STUDENT_A).get());

  // Unfiltered list queries must FAIL
  await assertFails(studentA.collection("subjects").get());
  await assertFails(studentA.collection("lectures").get());
  await assertFails(studentA.collection("exams").get());

  // Non-enrolled Student B cannot read Student A's batch document
  await assertFails(studentB.collection("subjects").doc("anatomy").get());

  // Student A cannot mutate teacher-uploaded items
  await assertFails(studentA.collection("lectures").doc("lec_anat_1").update({ title: "Hacked", updatedAt: pastDate(500) }));
  await assertFails(studentA.collection("exams").doc("exam_anat_1").delete());
});

test("Student can track own lectureProgress, submit homework, and mark own notifications as read", async () => {
  const teacher = adminContext().firestore();
  const studentA = testEnv.authenticatedContext(STUDENT_A).firestore();
  const now = pastDate(5000);

  // Lecture progress create & update
  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).collection("lectureProgress").doc("lec_anat_1").set({
      lectureId: "lec_anat_1",
      subjectId: "anatomy",
      positionSeconds: 420,
      completed: false,
      playbackSpeed: 1.25,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).collection("lectureProgress").doc("lec_anat_1").update({
      positionSeconds: 1120,
      completed: true,
      playbackSpeed: 1.5,
      updatedAt: pastDate(1000),
    })
  );

  // Homework submission create & update before reviewed
  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).collection("homeworkSubmissions").doc("hw_anat_1").set({
      homeworkId: "hw_anat_1",
      answerText: "Roots C5-T1 form upper, middle, and lower trunks...",
      status: "SUBMITTED",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).collection("homeworkSubmissions").doc("hw_anat_1").update({
      answerText: "Updated complete answer with clinical Erb palsy note.",
      updatedAt: pastDate(1000),
    })
  );

  // Student cannot forge REVIEWED status or teacherFeedback
  await assertFails(
    studentA.collection("users").doc(STUDENT_A).collection("homeworkSubmissions").doc("hw_anat_1").update({
      status: "REVIEWED",
      teacherFeedback: "10/10",
      updatedAt: pastDate(500),
    })
  );

  // Notification: teacher creates, student can ONLY mark read
  await assertSucceeds(
    teacher.collection("users").doc(STUDENT_A).collection("notifications").doc("notif_1").set({
      title: "New Homework Assigned",
      body: "Anatomy: Brachial Plexus & Upper Limb Clinical Questions",
      category: "HOMEWORK",
      read: false,
      senderName: "Dr. R. Sharma",
      dateLabel: "Just now",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).collection("notifications").doc("notif_1").update({
      read: true,
      updatedAt: pastDate(1000),
    })
  );

  // Student cannot edit notification title/body
  await assertFails(
    studentA.collection("users").doc(STUDENT_A).collection("notifications").doc("notif_1").update({
      title: "Altered",
      read: true,
      updatedAt: pastDate(500),
    })
  );
});
