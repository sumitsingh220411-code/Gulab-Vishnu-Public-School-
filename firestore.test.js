const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const crypto = require("node:crypto");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "sumitsingh220411@gmail.com";
const STUDENT_UID = "student_uid_101";
const STUDENT_B_UID = "student_uid_102";
const FACULTY_UID = "faculty_uid_201";
const OUTSIDER_UID = "outsider_uid_999";

let testEnv;

function hashPasscode(schoolUserId, passcode) {
  const normalized = schoolUserId.trim().toUpperCase().replace(/ /g, "_");
  return crypto
    .createHash("sha256")
    .update(`campuslink-v1:${normalized}:${passcode.trim()}`)
    .digest("hex");
}

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

function futureDate(offsetMs = 60000) {
  return new Date(Date.now() + offsetMs);
}

function adminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
}

function spoofedAdminDb() {
  return testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
}

function userDb(uid) {
  return testEnv.authenticatedContext(uid).firestore();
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

async function seedStudentAndFacultyProfiles() {
  const created = pastDate(10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("roster_accounts").doc("STU-101").set({
      schoolUserId: "STU-101",
      fullName: "Aarav Sharma",
      role: "STUDENT",
      gradeSection: "Grade 10-A",
      department: "Science",
      passcodeHash: hashPasscode("STU-101", "pass1234"),
      claimTokenHash: hashPasscode("STU-101", "pass1234"),
      status: "ACTIVE",
      linkedUid: STUDENT_UID,
      createdByUid: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      schoolUserId: "STU-101",
      fullName: "Aarav Sharma",
      role: "STUDENT",
      gradeSection: "Grade 10-A",
      department: "Science",
      active: true,
      notificationsEnabled: true,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(STUDENT_B_UID).set({
      userId: STUDENT_B_UID,
      schoolUserId: "STU-102",
      fullName: "Meera Nair",
      role: "STUDENT",
      gradeSection: "Grade 11-B",
      department: "Arts",
      active: true,
      notificationsEnabled: true,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(FACULTY_UID).set({
      userId: FACULTY_UID,
      schoolUserId: "FAC-201",
      fullName: "Prof. Kapoor",
      role: "FACULTY",
      gradeSection: "Faculty",
      department: "Mathematics",
      active: true,
      notificationsEnabled: true,
      createdAt: created,
      updatedAt: created,
    });
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("roster_accounts").get());
  await assertFails(unauth.collection("users").get());
  await assertFails(unauth.collection("class_schedules").get());
  await assertFails(unauth.collection("assignments").get());
  await assertFails(unauth.collection("attendance_records").get());
  await assertFails(unauth.collection("notices").get());
  await assertFails(unauth.collection("message_threads").get());
  await assertFails(unauth.collection("school_config").doc("profile").get());
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const spoofDb = spoofedAdminDb();
  const ts = pastDate();
  await assertFails(
    spoofDb.collection("roster_accounts").doc("STU-999").set({
      schoolUserId: "STU-999",
      fullName: "Fake Admin Entry",
      role: "STUDENT",
      gradeSection: "Grade 10-A",
      department: "Science",
      passcodeHash: hashPasscode("STU-999", "secret"),
      claimTokenHash: "",
      status: "ACTIVE",
      linkedUid: "",
      createdByUid: "spoof_uid",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(spoofDb.collection("roster_accounts").get());
});

test("Zero-trust School User ID & Passcode claim flow + role escalation prevention", async () => {
  const ts = pastDate(5000);
  const hash = hashPasscode("STU-2026-01", "MYKEY99");

  // Admin issues roster ID
  await assertSucceeds(
    adminDb().collection("roster_accounts").doc("STU-2026-01").set({
      schoolUserId: "STU-2026-01",
      fullName: "Riya Verma",
      role: "STUDENT",
      gradeSection: "Grade 10-A",
      department: "Science",
      passcodeHash: hash,
      claimTokenHash: "",
      status: "ACTIVE",
      linkedUid: "",
      createdByUid: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const studentDb = userDb(STUDENT_UID);

  // Student CANNOT read or list unclaimed roster records (prevents hash/PII scraping)
  await assertFails(studentDb.collection("roster_accounts").doc("STU-2026-01").get());
  await assertFails(studentDb.collection("roster_accounts").get());

  // Claim FAILS with wrong passcode hash
  await assertFails(
    studentDb.collection("roster_accounts").doc("STU-2026-01").update({
      linkedUid: STUDENT_UID,
      claimTokenHash: hashPasscode("STU-2026-01", "WRONGPASS"),
      updatedAt: pastDate(1000),
    })
  );

  // Claim SUCCEEDS with exact salted SHA-256 hash
  await assertSucceeds(
    studentDb.collection("roster_accounts").doc("STU-2026-01").update({
      linkedUid: STUDENT_UID,
      claimTokenHash: hash,
      updatedAt: pastDate(1000),
    })
  );

  // Now student can read their own linked roster doc
  await assertSucceeds(studentDb.collection("roster_accounts").doc("STU-2026-01").get());

  // Role escalation attempt when creating user profile MUST FAIL (trying ADMIN or FACULTY)
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      schoolUserId: "STU-2026-01",
      fullName: "Riya Verma",
      role: "ADMIN",
      gradeSection: "Grade 10-A",
      department: "Science",
      active: true,
      notificationsEnabled: true,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Shadow field injection (`id` or ghost field) MUST FAIL
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      id: STUDENT_UID,
      userId: STUDENT_UID,
      schoolUserId: "STU-2026-01",
      fullName: "Riya Verma",
      role: "STUDENT",
      gradeSection: "Grade 10-A",
      department: "Science",
      active: true,
      notificationsEnabled: true,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Valid profile matching roster SUCCEEDS
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      schoolUserId: "STU-2026-01",
      fullName: "Riya Verma",
      role: "STUDENT",
      gradeSection: "Grade 10-A",
      department: "Science",
      active: true,
      notificationsEnabled: true,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Owner can toggle notificationsEnabled, but CANNOT change role
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).update({
      notificationsEnabled: false,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "FACULTY",
      updatedAt: pastDate(500),
    })
  );

  // Another user cannot claim already-claimed ID
  await assertFails(
    userDb(OUTSIDER_UID).collection("roster_accounts").doc("STU-2026-01").update({
      linkedUid: OUTSIDER_UID,
      claimTokenHash: hash,
      updatedAt: pastDate(500),
    })
  );

  // Admin can remove user ID from roster
  await assertSucceeds(adminDb().collection("roster_accounts").doc("STU-2026-01").delete());
});

test("Schedules, Assignments, Progress, Attendance, and Notices enforce RBAC & query alignment", async () => {
  await seedStudentAndFacultyProfiles();
  const ts = pastDate(5000);
  const faculty = userDb(FACULTY_UID);
  const studentA = userDb(STUDENT_UID); // Grade 10-A, STU-101
  const studentB = userDb(STUDENT_B_UID); // Grade 11-B, STU-102

  // Faculty creates schedule for Grade 10-A
  await assertSucceeds(
    faculty.collection("class_schedules").doc("sched_1").set({
      title: "Calculus",
      subjectCode: "MATH-10",
      gradeSection: "Grade 10-A",
      dayOfWeek: 1,
      startTime: "09:00",
      endTime: "09:50",
      room: "Room 204",
      teacherName: "Prof. Kapoor",
      teacherUid: FACULTY_UID,
      createdByUid: FACULTY_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student CANNOT create schedule
  await assertFails(
    studentA.collection("class_schedules").doc("sched_bad").set({
      title: "Hacked Class",
      subjectCode: "HACK-1",
      gradeSection: "Grade 10-A",
      dayOfWeek: 1,
      startTime: "09:00",
      endTime: "09:50",
      room: "Room 1",
      teacherName: "Aarav",
      teacherUid: "",
      createdByUid: STUDENT_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student A queries own section -> succeeds; unfiltered query -> fails; Student B reads Grade 10-A -> fails
  await assertSucceeds(studentA.collection("class_schedules").where("gradeSection", "==", "Grade 10-A").get());
  await assertFails(studentA.collection("class_schedules").get());
  await assertFails(studentB.collection("class_schedules").doc("sched_1").get());

  // Faculty publishes assignment
  await assertSucceeds(
    faculty.collection("assignments").doc("asgn_1").set({
      title: "Derivative Worksheet",
      description: "Complete exercises 1-12",
      subject: "Mathematics",
      gradeSection: "Grade 10-A",
      dueAtMillis: Date.now() + 86400000,
      dueDateLabel: "Dec 05, 2026 • 5:00 PM",
      priority: "HIGH",
      teacherName: "Prof. Kapoor",
      createdByUid: FACULTY_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Future tampered timestamp MUST FAIL
  await assertFails(
    faculty.collection("assignments").doc("asgn_future").set({
      title: "Tampered",
      description: "",
      subject: "Math",
      gradeSection: "Grade 10-A",
      dueAtMillis: Date.now() + 86400000,
      dueDateLabel: "Tomorrow",
      priority: "LOW",
      teacherName: "Prof. Kapoor",
      createdByUid: FACULTY_UID,
      createdAt: futureDate(),
      updatedAt: futureDate(),
    })
  );

  // Student A updates own assignment progress subcollection; Student B cannot read or write A's progress
  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_UID).collection("assignment_progress").doc("asgn_1").set({
      assignmentId: "asgn_1",
      status: "IN_PROGRESS",
      reminderEnabled: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(studentA.collection("users").doc(STUDENT_UID).collection("assignment_progress").get());
  await assertFails(studentB.collection("users").doc(STUDENT_UID).collection("assignment_progress").get());

  // Attendance isolation per student
  await assertSucceeds(
    faculty.collection("attendance_records").doc("att_1").set({
      studentUid: STUDENT_UID,
      studentSchoolId: "STU-101",
      studentName: "Aarav Sharma",
      gradeSection: "Grade 10-A",
      subject: "Mathematics",
      dateLabel: "2026-12-03",
      status: "PRESENT",
      remarks: "On time",
      recordedByUid: FACULTY_UID,
      recordedByName: "Prof. Kapoor",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(studentA.collection("attendance_records").where("studentSchoolId", "==", "STU-101").get());
  await assertFails(studentA.collection("attendance_records").get());
  await assertFails(studentB.collection("attendance_records").doc("att_1").get());

  // Notices audience scoping
  await assertSucceeds(
    adminDb().collection("notices").doc("notice_1").set({
      title: "Midterm Exam Schedule",
      body: "Exams begin next Monday at 9 AM.",
      category: "DEADLINE",
      priority: "URGENT",
      targetAudience: "ALL",
      authorUid: ADMIN_UID,
      authorName: "School Admin",
      authorRole: "ADMIN",
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(studentA.collection("notices").where("targetAudience", "in", ["ALL", "Grade 10-A"]).get());
  await assertFails(studentA.collection("notices").get());
});

test("Direct Messaging Portal isolates participants, allows Admin monitoring, and locks CLOSED threads", async () => {
  await seedStudentAndFacultyProfiles();
  const ts = pastDate(5000);
  const studentA = userDb(STUDENT_UID);
  const faculty = userDb(FACULTY_UID);
  const outsider = userDb(STUDENT_B_UID);
  const participants = [STUDENT_UID, FACULTY_UID];

  // Student starts thread with Faculty
  await assertSucceeds(
    studentA.collection("message_threads").doc("thread_1").set({
      studentUid: STUDENT_UID,
      studentName: "Aarav Sharma",
      studentSchoolId: "STU-101",
      facultyUid: FACULTY_UID,
      facultyName: "Prof. Kapoor",
      facultySchoolId: "FAC-201",
      subject: "Question on Problem 4",
      participantUids: participants,
      lastMessagePreview: "Could you explain step 2?",
      lastSenderName: "Aarav Sharma",
      flagged: false,
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student posts message in subcollection
  await assertSucceeds(
    studentA.collection("message_threads").doc("thread_1").collection("messages").doc("msg_1").set({
      threadId: "thread_1",
      senderUid: STUDENT_UID,
      senderName: "Aarav Sharma",
      senderRole: "STUDENT",
      body: "Could you explain step 2?",
      participantUids: participants,
      createdAt: ts,
    })
  );

  // Faculty queries own threads & messages -> succeeds
  await assertSucceeds(faculty.collection("message_threads").where("participantUids", "array-contains", FACULTY_UID).get());
  await assertSucceeds(
    faculty.collection("message_threads").doc("thread_1").collection("messages")
      .where("participantUids", "array-contains", FACULTY_UID).get()
  );

  // Outsider student CANNOT read thread, messages, or post
  await assertFails(outsider.collection("message_threads").doc("thread_1").get());
  await assertFails(
    outsider.collection("message_threads").doc("thread_1").collection("messages").doc("msg_bad").set({
      threadId: "thread_1",
      senderUid: STUDENT_B_UID,
      senderName: "Meera Nair",
      senderRole: "STUDENT",
      body: "Snooping",
      participantUids: participants,
      createdAt: pastDate(1000),
    })
  );

  // Admin can monitor ALL threads and flag/close the thread
  await assertSucceeds(adminDb().collection("message_threads").get());
  await assertSucceeds(
    adminDb().collection("message_threads").doc("thread_1").update({
      flagged: true,
      status: "CLOSED",
      updatedAt: pastDate(1000),
    })
  );

  // Once CLOSED (terminal state lock), participants cannot post new messages or update thread
  await assertFails(
    studentA.collection("message_threads").doc("thread_1").collection("messages").doc("msg_after_close").set({
      threadId: "thread_1",
      senderUid: STUDENT_UID,
      senderName: "Aarav Sharma",
      senderRole: "STUDENT",
      body: "Trying after lock",
      participantUids: participants,
      createdAt: pastDate(500),
    })
  );
  await assertFails(
    studentA.collection("message_threads").doc("thread_1").update({
      lastMessagePreview: "Still trying",
      lastSenderName: "Aarav Sharma",
      updatedAt: pastDate(500),
    })
  );
});
