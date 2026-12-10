package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Rich standalone reactive prototype repository for Smart Campus – NEET UG Student Panel.
 * Pre-populated with comprehensive NEET UG 2026 curriculum (Physics, Chemistry, Botany, Zoology),
 * YouTube video lectures, Google Drive NCERT & PYQ study materials, monthly attendance records,
 * Daily Practice Problems (DPPs), NTA-pattern examinations, chapter-wise results, personalized
 * improvement plans, and real-time notifications.
 */
class SmartCampusRepository {

    private val _profile = MutableStateFlow(initialProfile())
    val profile: StateFlow<StudentProfile> = _profile.asStateFlow()

    private val _subjects = MutableStateFlow(initialSubjects())
    val subjects: StateFlow<List<Subject>> = _subjects.asStateFlow()

    private val _lectures = MutableStateFlow(initialLectures())
    val lectures: StateFlow<List<VideoLecture>> = _lectures.asStateFlow()

    private val _lectureProgress = MutableStateFlow(initialLectureProgress())
    val lectureProgress: StateFlow<List<LectureProgress>> = _lectureProgress.asStateFlow()

    private val _materials = MutableStateFlow(initialMaterials())
    val materials: StateFlow<List<StudyMaterial>> = _materials.asStateFlow()

    private val _attendance = MutableStateFlow(initialAttendance())
    val attendance: StateFlow<List<AttendanceRecord>> = _attendance.asStateFlow()

    private val _homework = MutableStateFlow(initialHomework())
    val homework: StateFlow<List<HomeworkAssignment>> = _homework.asStateFlow()

    private val _submissions = MutableStateFlow(initialSubmissions())
    val submissions: StateFlow<List<HomeworkSubmission>> = _submissions.asStateFlow()

    private val _exams = MutableStateFlow(initialExams())
    val exams: StateFlow<List<Examination>> = _exams.asStateFlow()

    private val _results = MutableStateFlow(initialResults())
    val results: StateFlow<List<ExamResult>> = _results.asStateFlow()

    private val _improvementPlans = MutableStateFlow(initialImprovementPlans())
    val improvementPlans: StateFlow<List<ImprovementPlan>> = _improvementPlans.asStateFlow()

    private val _notifications = MutableStateFlow(initialNotifications())
    val notifications: StateFlow<List<CampusNotification>> = _notifications.asStateFlow()

    private val _announcements = MutableStateFlow(initialAnnouncements())
    val announcements: StateFlow<List<Announcement>> = _announcements.asStateFlow()

    fun updateProfile(
        displayName: String,
        course: String,
        semester: String,
        collegeName: String,
        phone: String
    ) {
        _profile.update { current ->
            current.copy(
                displayName = displayName.trim().ifBlank { current.displayName },
                course = course.trim().ifBlank { current.course },
                semester = semester.trim().ifBlank { current.semester },
                collegeName = collegeName.trim().ifBlank { current.collegeName },
                phone = phone.trim()
            )
        }
    }

    fun updatePreferences(
        notifyLectures: Boolean,
        notifyHomework: Boolean,
        notifyExams: Boolean,
        notifyAnnouncements: Boolean,
        privacyShowActivity: Boolean
    ) {
        _profile.update { current ->
            current.copy(
                notifyLectures = notifyLectures,
                notifyHomework = notifyHomework,
                notifyExams = notifyExams,
                notifyAnnouncements = notifyAnnouncements,
                privacyShowActivity = privacyShowActivity
            )
        }
    }

    fun saveLectureProgress(
        lectureId: String,
        subjectId: String,
        positionSeconds: Long,
        completed: Boolean,
        playbackSpeed: Double
    ) {
        _lectureProgress.update { list ->
            val updatedItem = LectureProgress(
                id = lectureId,
                lectureId = lectureId,
                subjectId = subjectId,
                positionSeconds = positionSeconds.coerceAtLeast(0L),
                completed = completed,
                playbackSpeed = playbackSpeed.coerceIn(0.5, 2.5)
            )
            if (list.any { it.lectureId == lectureId }) {
                list.map { if (it.lectureId == lectureId) updatedItem else it }
            } else {
                list + updatedItem
            }
        }
    }

    fun submitHomework(homeworkId: String, answerText: String) {
        val clean = answerText.trim()
        if (clean.isEmpty()) return
        _submissions.update { list ->
            val existing = list.firstOrNull { it.homeworkId == homeworkId }
            val updated = HomeworkSubmission(
                id = homeworkId,
                homeworkId = homeworkId,
                answerText = clean,
                status = existing?.status ?: "SUBMITTED",
                teacherFeedback = existing?.teacherFeedback ?: ""
            )
            if (existing != null) {
                list.map { if (it.homeworkId == homeworkId) updated else it }
            } else {
                list + updated
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        _notifications.update { list ->
            list.map { if (it.id == notificationId) it.copy(read = true) else it }
        }
    }

    fun markAllNotificationsRead() {
        _notifications.update { list ->
            list.map { it.copy(read = true) }
        }
    }

    fun resetPrototypeData() {
        _profile.value = initialProfile()
        _lectureProgress.value = initialLectureProgress()
        _submissions.value = initialSubmissions()
        _notifications.value = initialNotifications()
    }

    private companion object {
        fun initialProfile() = StudentProfile(
            id = "student_041",
            userId = "student_041",
            displayName = "Aarav Sharma",
            studentCode = "NEET-2026-041",
            email = "aarav.sharma@smartcampus.edu",
            course = "NEET UG 2026 (Medical)",
            semester = "Class 12 • Target Batch",
            collegeName = "Smart Campus NEET Academy",
            phone = "+91 98765 43210",
            role = "student"
        )

        fun initialSubjects() = listOf(
            Subject(
                id = "physics",
                name = "Physics",
                code = "PHY-NEET",
                description = "Mechanics, Electrostatics, Current Electricity, Ray Optics, Magnetism & Modern Physics for NEET UG.",
                teacherName = "Prof. Vikram Verma",
                accentHex = "#00E5FF",
                chapterCount = 14
            ),
            Subject(
                id = "chemistry",
                name = "Chemistry",
                code = "CHEM-NEET",
                description = "Physical Chemistry numericals, Organic reaction mechanisms, GOC, Coordination & NCERT Inorganic.",
                teacherName = "Dr. Ananya Deshmukh",
                accentHex = "#2E7DFF",
                chapterCount = 16
            ),
            Subject(
                id = "botany",
                name = "Botany",
                code = "BOT-NEET",
                description = "Cell Biology, Genetics, Molecular Basis of Inheritance, Plant Physiology & NCERT Ecology.",
                teacherName = "Dr. Meera Nair",
                accentHex = "#00E676",
                chapterCount = 12
            ),
            Subject(
                id = "zoology",
                name = "Zoology",
                code = "ZOO-NEET",
                description = "Human Physiology, Human Reproduction, Biotechnology, Immunity & Evolution (100% NCERT focused).",
                teacherName = "Dr. Raghav Kulkarni",
                accentHex = "#9D4EDD",
                chapterCount = 12
            )
        )

        fun initialLectures() = listOf(
            VideoLecture(
                id = "lec_phy_1",
                subjectId = "physics",
                subjectName = "Physics",
                chapterNumber = 1,
                chapterTitle = "Electrostatics",
                title = "Gauss's Law, Electric Flux & Dipole Field Shortcuts",
                youtubeVideoId = "uBGl2BujkPQ",
                durationLabel = "14:20",
                durationSeconds = 860,
                teacherName = "Prof. Vikram Verma",
                uploadedDateLabel = "01 Dec 2026",
                orderIndex = 1
            ),
            VideoLecture(
                id = "lec_phy_2",
                subjectId = "physics",
                subjectName = "Physics",
                chapterNumber = 2,
                chapterTitle = "Current Electricity",
                title = "Kirchhoff's Laws, Wheatstone Bridge & RC Circuits",
                youtubeVideoId = "f-FF7Qigd3U",
                durationLabel = "16:45",
                durationSeconds = 1005,
                teacherName = "Prof. Vikram Verma",
                uploadedDateLabel = "04 Dec 2026",
                orderIndex = 2
            ),
            VideoLecture(
                id = "lec_chem_1",
                subjectId = "chemistry",
                subjectName = "Chemistry",
                chapterNumber = 1,
                chapterTitle = "Chemical Bonding",
                title = "VSEPR Theory, Hybridization & MOT Bond Order Tricks",
                youtubeVideoId = "X9ZZ6tcxArI",
                durationLabel = "12:15",
                durationSeconds = 735,
                teacherName = "Dr. Ananya Deshmukh",
                uploadedDateLabel = "03 Dec 2026",
                orderIndex = 1
            ),
            VideoLecture(
                id = "lec_chem_2",
                subjectId = "chemistry",
                subjectName = "Chemistry",
                chapterNumber = 2,
                chapterTitle = "Organic Reaction Mechanisms",
                title = "SN1 vs SN2, E1/E2 & Carbocation Rearrangement for NEET",
                youtubeVideoId = "rguKwZ8GLdI",
                durationLabel = "18:10",
                durationSeconds = 1090,
                teacherName = "Dr. Ananya Deshmukh",
                uploadedDateLabel = "07 Dec 2026",
                orderIndex = 2
            ),
            VideoLecture(
                id = "lec_bot_1",
                subjectId = "botany",
                subjectName = "Botany",
                chapterNumber = 1,
                chapterTitle = "Molecular Basis of Inheritance",
                title = "DNA Replication, Transcription & Lac Operon NCERT Mastery",
                youtubeVideoId = "uBGl2BujkPQ",
                durationLabel = "19:30",
                durationSeconds = 1170,
                teacherName = "Dr. Meera Nair",
                uploadedDateLabel = "05 Dec 2026",
                orderIndex = 1
            ),
            VideoLecture(
                id = "lec_bot_2",
                subjectId = "botany",
                subjectName = "Botany",
                chapterNumber = 2,
                chapterTitle = "Photosynthesis in Higher Plants",
                title = "C3 vs C4 Pathway & Chemiosmotic Hypothesis Rapid Revision",
                youtubeVideoId = "X9ZZ6tcxArI",
                durationLabel = "15:40",
                durationSeconds = 940,
                teacherName = "Dr. Meera Nair",
                uploadedDateLabel = "08 Dec 2026",
                orderIndex = 2
            ),
            VideoLecture(
                id = "lec_zoo_1",
                subjectId = "zoology",
                subjectName = "Zoology",
                chapterNumber = 1,
                chapterTitle = "Body Fluids & Circulation",
                title = "Cardiac Cycle, ECG Waves & Double Circulation (NCERT)",
                youtubeVideoId = "FLBMwcvOaEo",
                durationLabel = "11:35",
                durationSeconds = 695,
                teacherName = "Dr. Raghav Kulkarni",
                uploadedDateLabel = "02 Dec 2026",
                orderIndex = 1
            ),
            VideoLecture(
                id = "lec_zoo_2",
                subjectId = "zoology",
                subjectName = "Zoology",
                chapterNumber = 2,
                chapterTitle = "Breathing & Exchange of Gases",
                title = "Alveolar Diffusion, Bohr Effect & O2-Hb Dissociation Curve",
                youtubeVideoId = "bHZsvBdUC2I",
                durationLabel = "13:05",
                durationSeconds = 785,
                teacherName = "Dr. Raghav Kulkarni",
                uploadedDateLabel = "09 Dec 2026",
                orderIndex = 2
            )
        )

        fun initialLectureProgress() = listOf(
            LectureProgress(
                id = "lec_phy_1",
                lectureId = "lec_phy_1",
                subjectId = "physics",
                positionSeconds = 860,
                completed = true,
                playbackSpeed = 1.25
            ),
            LectureProgress(
                id = "lec_phy_2",
                lectureId = "lec_phy_2",
                subjectId = "physics",
                positionSeconds = 420,
                completed = false,
                playbackSpeed = 1.0
            ),
            LectureProgress(
                id = "lec_zoo_1",
                lectureId = "lec_zoo_1",
                subjectId = "zoology",
                positionSeconds = 695,
                completed = true,
                playbackSpeed = 1.5
            )
        )

        fun initialMaterials() = listOf(
            StudyMaterial(
                id = "mat_phy_1",
                subjectId = "physics",
                subjectName = "Physics",
                chapterNumber = 1,
                chapterTitle = "Electrostatics",
                title = "Electrostatics Formula Sheet & High-Yield NCERT Notes (PDF)",
                category = "PDF_NOTES",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "4.2 MB",
                allowDownload = true,
                teacherName = "Prof. Vikram Verma",
                uploadedDateLabel = "02 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_phy_2",
                subjectId = "physics",
                subjectName = "Physics",
                chapterNumber = 2,
                chapterTitle = "Current Electricity",
                title = "Current Electricity Top 100 NEET Numericals & Shortcut Sheet",
                category = "IMPORTANT_QUESTIONS",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "2.8 MB",
                allowDownload = true,
                teacherName = "Prof. Vikram Verma",
                uploadedDateLabel = "05 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_chem_1",
                subjectId = "chemistry",
                subjectName = "Chemistry",
                chapterNumber = 2,
                chapterTitle = "Organic Reaction Mechanisms",
                title = "All NCERT Named Organic Reactions & Reagent Wall Chart",
                category = "REFERENCE",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "5.1 MB",
                allowDownload = false,
                teacherName = "Dr. Ananya Deshmukh",
                uploadedDateLabel = "06 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_chem_2",
                subjectId = "chemistry",
                subjectName = "Chemistry",
                chapterNumber = 1,
                chapterTitle = "Chemical Bonding",
                title = "NTA NEET Previous 15 Years Solved Chemistry PYQ Bank",
                category = "PYQ",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "6.4 MB",
                allowDownload = true,
                teacherName = "Dr. Ananya Deshmukh",
                uploadedDateLabel = "07 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_bot_1",
                subjectId = "botany",
                subjectName = "Botany",
                chapterNumber = 1,
                chapterTitle = "Molecular Basis of Inheritance",
                title = "NCERT Line-by-Line Highlighted Genetics & Operon Notes",
                category = "PDF_NOTES",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "3.9 MB",
                allowDownload = true,
                teacherName = "Dr. Meera Nair",
                uploadedDateLabel = "04 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_zoo_1",
                subjectId = "zoology",
                subjectName = "Zoology",
                chapterNumber = 1,
                chapterTitle = "Body Fluids & Circulation",
                title = "Human Physiology NCERT Labeled Diagrams & Practical Workbook",
                category = "PRACTICAL_NOTES",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "3.5 MB",
                allowDownload = true,
                teacherName = "Dr. Raghav Kulkarni",
                uploadedDateLabel = "08 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_zoo_2",
                subjectId = "zoology",
                subjectName = "Zoology",
                chapterNumber = 2,
                chapterTitle = "Breathing & Exchange of Gases",
                title = "Assertion-Reason & Statement MCQ Booster Mind Maps",
                category = "ADDITIONAL",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "1.8 MB",
                allowDownload = true,
                teacherName = "Dr. Raghav Kulkarni",
                uploadedDateLabel = "09 Dec 2026"
            )
        )

        fun initialAttendance(): List<AttendanceRecord> {
            val specs = listOf(
                Triple(1, "PRESENT", "Physics"),
                Triple(2, "PRESENT", "Zoology"),
                Triple(3, "PRESENT", "Chemistry"),
                Triple(4, "ABSENT", "Physics"),
                Triple(5, "PRESENT", "Botany"),
                Triple(6, "HOLIDAY", ""),
                Triple(7, "PRESENT", "Zoology"),
                Triple(8, "PRESENT", "Physics"),
                Triple(9, "PRESENT", "Chemistry"),
                Triple(10, "PRESENT", "Botany"),
                Triple(11, "PRESENT", "Physics"),
                Triple(12, "ABSENT", "Chemistry"),
                Triple(13, "HOLIDAY", ""),
                Triple(14, "PRESENT", "Zoology"),
                Triple(15, "PRESENT", "Botany"),
                Triple(16, "PRESENT", "Physics"),
                Triple(17, "PRESENT", "Chemistry"),
                Triple(18, "ABSENT", "Botany"),
                Triple(19, "PRESENT", "Zoology"),
                Triple(20, "HOLIDAY", ""),
                Triple(21, "PRESENT", "Physics"),
                Triple(22, "NOT_UPDATED", "")
            )
            return specs.map { (day, status, subject) ->
                val dayStr = day.toString().padStart(2, '0')
                AttendanceRecord(
                    id = "2026-12-$dayStr",
                    dateIso = "2026-12-$dayStr",
                    monthKey = "2026-12",
                    dayOfMonth = day.toLong(),
                    status = status,
                    subjectId = subject.lowercase(),
                    subjectName = subject,
                    markedBy = if (status == "HOLIDAY") "Academic Calendar" else "Prof. Vikram Verma"
                )
            }
        }

        fun initialHomework(): List<HomeworkAssignment> {
            val nowMs = System.currentTimeMillis()
            return listOf(
                HomeworkAssignment(
                    id = "hw_phy_1",
                    subjectId = "physics",
                    subjectName = "Physics",
                    title = "DPP #14: Gauss's Law & Capacitor Networks",
                    questions = listOf(
                        "1. A charge q is placed at the centre of one face of a cube of side a. Find the electric flux passing through the cube.",
                        "2. Derive equivalent capacitance for a symmetrical Wheatstone capacitor bridge with dielectric slab k.",
                        "3. Calculate the energy lost when two charged capacitors (4µF at 20V and 6µF at 10V) are connected in parallel."
                    ),
                    assignedDateLabel = "09 Dec 2026",
                    deadlineLabel = "15 Dec 2026",
                    deadlineEpochMs = nowMs + 86400000L * 6,
                    isNewlyAssigned = true,
                    teacherName = "Prof. Vikram Verma",
                    submissionEnabled = true
                ),
                HomeworkAssignment(
                    id = "hw_bot_1",
                    subjectId = "botany",
                    subjectName = "Botany",
                    title = "DPP #11: Molecular Basis of Inheritance (NCERT)",
                    questions = listOf(
                        "1. Explain why both strands of DNA are not copied during transcription in eukaryotes.",
                        "2. Differentiate between negative and positive regulation of the Lac Operon with inducer role."
                    ),
                    assignedDateLabel = "05 Dec 2026",
                    deadlineLabel = "13 Dec 2026",
                    deadlineEpochMs = nowMs + 86400000L * 4,
                    isNewlyAssigned = false,
                    teacherName = "Dr. Meera Nair",
                    submissionEnabled = true
                ),
                HomeworkAssignment(
                    id = "hw_zoo_1",
                    subjectId = "zoology",
                    subjectName = "Zoology",
                    title = "DPP #09: Cardiac Cycle & ECG Wave Interpretation",
                    questions = listOf(
                        "1. Correlate the P-wave, QRS complex, and T-wave of a standard ECG with cardiac electrical events.",
                        "2. Calculate cardiac output for a student with heart rate 72 bpm and stroke volume 70 mL."
                    ),
                    assignedDateLabel = "02 Dec 2026",
                    deadlineLabel = "08 Dec 2026",
                    deadlineEpochMs = nowMs - 86400000L,
                    isNewlyAssigned = false,
                    teacherName = "Dr. Raghav Kulkarni",
                    submissionEnabled = true
                ),
                HomeworkAssignment(
                    id = "hw_chem_1",
                    subjectId = "chemistry",
                    subjectName = "Chemistry",
                    title = "DPP #08: Organic SN1/SN2 & Carbocation Stability",
                    questions = listOf(
                        "1. Arrange benzyl, allyl, 3°, 2°, and 1° halides in decreasing order of SN1 reactivity with justification.",
                        "2. Predict the major product of 3-methylbutan-2-ol treated with HBr showing hydride shift."
                    ),
                    assignedDateLabel = "29 Nov 2026",
                    deadlineLabel = "04 Dec 2026",
                    deadlineEpochMs = nowMs - 86400000L * 4,
                    isNewlyAssigned = false,
                    teacherName = "Dr. Ananya Deshmukh",
                    submissionEnabled = true
                )
            )
        }

        fun initialSubmissions() = listOf(
            HomeworkSubmission(
                id = "hw_zoo_1",
                homeworkId = "hw_zoo_1",
                answerText = "1. P-wave represents atrial depolarization, QRS complex represents ventricular depolarization, and T-wave represents ventricular repolarization. 2. Cardiac Output = Heart Rate x Stroke Volume = 72 x 70 mL = 5040 mL/min (~5.04 L/min).",
                status = "REVIEWED",
                teacherFeedback = "Spot-on NCERT accuracy! Great formula presentation — full 8/8 marks."
            )
        )

        fun initialExams() = listOf(
            Examination(
                id = "exam_neet_live",
                subjectId = "physics",
                subjectName = "Physics & Zoology",
                title = "NEET Part Test 04: Electrostatics & Human Physiology",
                dateLabel = "10 Dec 2026",
                startTimeLabel = "LIVE NOW",
                durationMinutes = 45,
                instructions = "45 NTA-pattern MCQs (+4 for correct, -1 for incorrect). Complete within the live countdown timer.",
                examUrl = "https://forms.google.com/",
                status = "ACTIVE",
                teacherName = "Prof. Vikram Verma"
            ),
            Examination(
                id = "exam_neet_mock",
                subjectId = "zoology",
                subjectName = "All-India NEET Full Syllabus",
                title = "Grand NEET UG 2026 Mock Test (720 Marks)",
                dateLabel = "15 Dec 2026",
                startTimeLabel = "02:00 PM",
                durationMinutes = 180,
                instructions = "180 MCQs (Physics 45, Chemistry 45, Botany 45, Zoology 45). Exact NTA NEET UG marking scheme (+4 / -1).",
                examUrl = "https://forms.google.com/",
                status = "UPCOMING",
                teacherName = "NEET Examination Cell"
            ),
            Examination(
                id = "exam_chem_drill",
                subjectId = "chemistry",
                subjectName = "Chemistry & Botany",
                title = "NCERT Assertion-Reason & Organic Speed Drill",
                dateLabel = "19 Dec 2026",
                startTimeLabel = "10:00 AM",
                durationMinutes = 60,
                instructions = "60 high-yield statement and assertion-reason MCQs from Organic Chemistry and Genetics.",
                examUrl = "https://forms.google.com/",
                status = "UPCOMING",
                teacherName = "Dr. Ananya Deshmukh"
            ),
            Examination(
                id = "exam_major_3",
                subjectId = "botany",
                subjectName = "NEET Major Test 03",
                title = "Major Test 03: Mechanics, GOC & Cell Biology",
                dateLabel = "01 Dec 2026",
                startTimeLabel = "02:00 PM",
                durationMinutes = 180,
                instructions = "Completed test. View your subject-wise accuracy and chapter breakdown in the Results dashboard.",
                examUrl = "https://forms.google.com/",
                status = "COMPLETED",
                teacherName = "NEET Examination Cell"
            )
        )

        fun initialResults() = listOf(
            ExamResult(
                id = "res_phy_1",
                examId = "exam_major_3",
                examTitle = "NEET Major Test 03",
                subjectId = "physics",
                subjectName = "Physics",
                chapterNumber = 1,
                chapterTitle = "Electrostatics",
                marksObtained = 32.0,
                maxMarks = 40.0,
                previousMarksPercent = 70.0,
                examDateLabel = "02 Dec 2026",
                remarks = "Strong Gauss's law speed; watch sign conventions"
            ),
            ExamResult(
                id = "res_phy_2",
                examId = "exam_major_3",
                examTitle = "NEET Major Test 03",
                subjectId = "physics",
                subjectName = "Physics",
                chapterNumber = 2,
                chapterTitle = "Current Electricity",
                marksObtained = 24.0,
                maxMarks = 40.0,
                previousMarksPercent = 52.0,
                examDateLabel = "02 Dec 2026",
                remarks = "Reduce -1 negative errors in bridge circuits"
            ),
            ExamResult(
                id = "res_chem_1",
                examId = "exam_major_3",
                examTitle = "NEET Major Test 03",
                subjectId = "chemistry",
                subjectName = "Chemistry",
                chapterNumber = 1,
                chapterTitle = "Chemical Bonding",
                marksObtained = 36.0,
                maxMarks = 40.0,
                previousMarksPercent = 78.0,
                examDateLabel = "02 Dec 2026",
                remarks = "Excellent VSEPR & MOT bond-order accuracy"
            ),
            ExamResult(
                id = "res_chem_2",
                examId = "exam_major_3",
                examTitle = "NEET Major Test 03",
                subjectId = "chemistry",
                subjectName = "Chemistry",
                chapterNumber = 2,
                chapterTitle = "Organic Reaction Mechanisms",
                marksObtained = 28.0,
                maxMarks = 40.0,
                previousMarksPercent = 62.0,
                examDateLabel = "04 Dec 2026",
                remarks = "Revise reagent selectivity for SN1 vs E1"
            ),
            ExamResult(
                id = "res_bot_1",
                examId = "exam_major_3",
                examTitle = "NEET Major Test 03",
                subjectId = "botany",
                subjectName = "Botany",
                chapterNumber = 1,
                chapterTitle = "Molecular Basis of Inheritance",
                marksObtained = 46.0,
                maxMarks = 50.0,
                previousMarksPercent = 82.0,
                examDateLabel = "01 Dec 2026",
                remarks = "Top percentile accuracy in NCERT genetics MCQs"
            ),
            ExamResult(
                id = "res_bot_2",
                examId = "exam_major_3",
                examTitle = "NEET Major Test 03",
                subjectId = "botany",
                subjectName = "Botany",
                chapterNumber = 2,
                chapterTitle = "Photosynthesis in Higher Plants",
                marksObtained = 40.0,
                maxMarks = 50.0,
                previousMarksPercent = 71.0,
                examDateLabel = "05 Dec 2026",
                remarks = "Solid C4 Kranz anatomy recall"
            ),
            ExamResult(
                id = "res_zoo_1",
                examId = "exam_major_3",
                examTitle = "NEET Major Test 03",
                subjectId = "zoology",
                subjectName = "Zoology",
                chapterNumber = 1,
                chapterTitle = "Body Fluids & Circulation",
                marksObtained = 44.0,
                maxMarks = 50.0,
                previousMarksPercent = 76.0,
                examDateLabel = "06 Dec 2026",
                remarks = "Accurate ECG & cardiac cycle statement answers"
            )
        )

        fun initialImprovementPlans() = listOf(
            ImprovementPlan(
                id = "plan_phy",
                subjectId = "physics",
                subjectName = "Physics",
                focusChapters = listOf("Current Electricity", "Ray Optics", "Rotational Motion"),
                teacherMessage = "Your conceptual grip is growing fast, Aarav! Focus on timed 1-minute numericals in Current Electricity and skip risky guesses to eliminate -1 negative marking.",
                suggestedActivities = listOf(
                    "Solve 25 Kirchhoff & Meter Bridge PYQs in 30 minutes",
                    "Revise Electrostatics Formula Sheet in Study Materials",
                    "Complete Physics Lecture 2 on RC Circuits"
                ),
                targetScorePercent = 88,
                currentScorePercent = 70,
                priority = "HIGH",
                teacherName = "Prof. Vikram Verma"
            ),
            ImprovementPlan(
                id = "plan_chem",
                subjectId = "chemistry",
                subjectName = "Chemistry",
                focusChapters = listOf("Organic Reaction Mechanisms", "Electrochemistry"),
                teacherMessage = "Revise the NCERT Named Reactions & Reagent Chart for 15 minutes every morning before attempting Organic MCQs.",
                suggestedActivities = listOf(
                    "Practice 20 SN1/SN2 & Carbocation Rearrangement problems",
                    "Review NTA 15-Year Chemistry PYQ Bank in Study Materials"
                ),
                targetScorePercent = 88,
                currentScorePercent = 80,
                priority = "MEDIUM",
                teacherName = "Dr. Ananya Deshmukh"
            ),
            ImprovementPlan(
                id = "plan_zoo",
                subjectId = "zoology",
                subjectName = "Zoology",
                focusChapters = listOf("Breathing & Exchange of Gases", "Biotechnology"),
                teacherMessage = "Outstanding 88%+ consistency in Human Physiology! Polish Oxygen-Haemoglobin dissociation curve shifts to aim for 350+/360 in NEET Biology.",
                suggestedActivities = listOf(
                    "Watch Zoology Lecture 2 on Bohr Effect & O2-Hb Curve",
                    "Solve 30 NCERT Assertion-Reason MCQs from Booster Sheet"
                ),
                targetScorePercent = 95,
                currentScorePercent = 88,
                priority = "LOW",
                teacherName = "Dr. Raghav Kulkarni"
            )
        )

        fun initialNotifications() = listOf(
            CampusNotification(
                id = "notif_1",
                title = "Live Test Active: NEET Part Test 04",
                body = "Your 45-minute Physics & Human Physiology test (+4/-1 pattern) is live now. Tap START EXAM.",
                category = "EXAM",
                read = false,
                senderName = "Prof. Vikram Verma",
                dateLabel = "5m ago"
            ),
            CampusNotification(
                id = "notif_2",
                title = "New Physics DPP #14 Assigned",
                body = "Gauss's Law & Capacitor Networks DPP uploaded. Submit solutions before 15 Dec 2026.",
                category = "HOMEWORK",
                read = false,
                senderName = "Prof. Vikram Verma",
                dateLabel = "1h ago"
            ),
            CampusNotification(
                id = "notif_3",
                title = "NEET Major Test 03 Results Live",
                body = "Your Physics, Chemistry, Botany & Zoology chapter-wise analytics and growth trends are published.",
                category = "RESULT",
                read = false,
                senderName = "NEET Examination Cell",
                dateLabel = "4h ago"
            ),
            CampusNotification(
                id = "notif_4",
                title = "New NEET Improvement Plan Shared",
                body = "Prof. Vikram Verma updated your Physics target plan (Current Electricity, Ray Optics, Rotational Motion).",
                category = "IMPROVEMENT",
                read = false,
                senderName = "Prof. Vikram Verma",
                dateLabel = "Yesterday"
            ),
            CampusNotification(
                id = "notif_5",
                title = "New Zoology Lecture Uploaded",
                body = "Breathing & Exchange of Gases: Bohr Effect & O2-Hb Dissociation Curve (13:05).",
                category = "LECTURE",
                read = true,
                senderName = "Dr. Raghav Kulkarni",
                dateLabel = "2d ago"
            ),
            CampusNotification(
                id = "notif_6",
                title = "December Batch Attendance Verified",
                body = "Your NEET Target Batch attendance is recorded at 84% across 19 working days.",
                category = "ATTENDANCE",
                read = true,
                senderName = "Academic Coordinator",
                dateLabel = "3d ago"
            )
        )

        fun initialAnnouncements() = listOf(
            Announcement(
                id = "ann_1",
                title = "All-India NEET UG 2026 Full Mock Series Schedule",
                body = "720-mark NTA pattern Grand Mock Tests start on 15 Dec 2026 at 02:00 PM sharp. Revise NCERT Physics, Chemistry & Biology formula sheets beforehand.",
                category = "EXAM",
                authorName = "Academic Director • NEET Wing",
                dateLabel = "10 Dec 2026",
                pinned = true
            ),
            Announcement(
                id = "ann_2",
                title = "NTA 15-Year Solved PYQ Bank Added to Drive Library",
                body = "Chapter-wise NEET UG Previous 15 Years Solved Question Banks for Physics, Chemistry, Botany, and Zoology are now live in Study Materials.",
                category = "ACADEMIC",
                authorName = "Dr. Ananya Deshmukh",
                dateLabel = "07 Dec 2026",
                pinned = false
            ),
            Announcement(
                id = "ann_3",
                title = "NCERT Line-by-Line Biology Rapid Revision Bootcamp",
                body = "Join the live marathon session on Human Physiology & Genetics diagrams this Sunday at 10:00 AM for NEET Target Batch students.",
                category = "GENERAL",
                authorName = "Student Mentorship Cell",
                dateLabel = "04 Dec 2026",
                pinned = false
            )
        )
    }
}
