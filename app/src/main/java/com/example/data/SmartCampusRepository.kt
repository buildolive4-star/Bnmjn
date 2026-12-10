package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Rich standalone reactive prototype repository for Smart Campus Student Panel.
 * Pre-populated with comprehensive BHMS Semester 3 curriculum, real YouTube educational videos,
 * Google Drive study materials, monthly attendance records, homework assignments, examinations,
 * chapter-wise results, personalized improvement plans, and real-time notification states.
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
            studentCode = "SC-2026-041",
            email = "aarav.sharma@smartcampus.edu",
            course = "BHMS (Homoeopathic Medicine)",
            semester = "Semester 3",
            collegeName = "National Homoeopathic Medical College",
            phone = "+91 98765 43210",
            role = "student"
        )

        fun initialSubjects() = listOf(
            Subject(
                id = "anatomy",
                name = "Anatomy",
                code = "ANAT-201",
                description = "Human gross anatomy, osteology, neuroanatomy, and clinical dissection correlations.",
                teacherName = "Dr. Raghav Sharma",
                accentHex = "#00E5FF",
                chapterCount = 8
            ),
            Subject(
                id = "physiology",
                name = "Physiology",
                code = "PHYS-202",
                description = "Cardiovascular, respiratory, renal, endocrine, and systemic human physiology.",
                teacherName = "Dr. Meera Kulkarni",
                accentHex = "#2E7DFF",
                chapterCount = 7
            ),
            Subject(
                id = "pharmacy",
                name = "Homoeopathic Pharmacy",
                code = "PHAR-203",
                description = "Potentization scales, drug vehicles, mother tinctures, and pharmacopoeia standards.",
                teacherName = "Prof. Arvind Deshmukh",
                accentHex = "#9D4EDD",
                chapterCount = 6
            ),
            Subject(
                id = "organon",
                name = "Organon of Medicine",
                code = "ORGN-204",
                description = "Hahnemannian aphorisms, vital force philosophy, miasms, and holistic case-taking.",
                teacherName = "Dr. Kavita Nair",
                accentHex = "#00E676",
                chapterCount = 6
            ),
            Subject(
                id = "materia_medica",
                name = "Homoeopathic Materia Medica",
                code = "MATM-205",
                description = "Constitutional drug pictures, polychrest remedies, thermal modalities, and repertory.",
                teacherName = "Dr. S. K. Chatterjee",
                accentHex = "#FFB800",
                chapterCount = 9
            )
        )

        fun initialLectures() = listOf(
            VideoLecture(
                id = "lec_anat_1",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 1,
                chapterTitle = "General Anatomy",
                title = "Anatomical Planes, Terminology & Tissue Architecture",
                youtubeVideoId = "uBGl2BujkPQ",
                durationLabel = "11:20",
                durationSeconds = 680,
                teacherName = "Dr. Raghav Sharma",
                uploadedDateLabel = "01 Dec 2026",
                orderIndex = 1
            ),
            VideoLecture(
                id = "lec_anat_2",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 2,
                chapterTitle = "Upper Limb",
                title = "Brachial Plexus & Upper Limb Nerve Supply Mastery",
                youtubeVideoId = "f-FF7Qigd3U",
                durationLabel = "14:45",
                durationSeconds = 885,
                teacherName = "Dr. Raghav Sharma",
                uploadedDateLabel = "04 Dec 2026",
                orderIndex = 2
            ),
            VideoLecture(
                id = "lec_anat_3",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 3,
                chapterTitle = "Thorax",
                title = "Thoracic Cavity, Mediastinum & Cardiac Chambers",
                youtubeVideoId = "X9ZZ6tcxArI",
                durationLabel = "10:15",
                durationSeconds = 615,
                teacherName = "Dr. Raghav Sharma",
                uploadedDateLabel = "08 Dec 2026",
                orderIndex = 3
            ),
            VideoLecture(
                id = "lec_phys_1",
                subjectId = "physiology",
                subjectName = "Physiology",
                chapterNumber = 1,
                chapterTitle = "Cardiovascular System",
                title = "Cardiac Cycle, ECG Waves & Blood Pressure Control",
                youtubeVideoId = "FLBMwcvOaEo",
                durationLabel = "10:35",
                durationSeconds = 635,
                teacherName = "Dr. Meera Kulkarni",
                uploadedDateLabel = "03 Dec 2026",
                orderIndex = 1
            ),
            VideoLecture(
                id = "lec_phys_2",
                subjectId = "physiology",
                subjectName = "Physiology",
                chapterNumber = 2,
                chapterTitle = "Respiratory Physiology",
                title = "Alveolar Ventilation, Gas Diffusion & Oxygen Curve",
                youtubeVideoId = "bHZsvBdUC2I",
                durationLabel = "11:05",
                durationSeconds = 665,
                teacherName = "Dr. Meera Kulkarni",
                uploadedDateLabel = "07 Dec 2026",
                orderIndex = 2
            ),
            VideoLecture(
                id = "lec_phar_1",
                subjectId = "pharmacy",
                subjectName = "Homoeopathic Pharmacy",
                chapterNumber = 1,
                chapterTitle = "Potentization & Scales",
                title = "Decimal, Centesimal & 50 Millesimal (LM) Scales",
                youtubeVideoId = "rguKwZ8GLdI",
                durationLabel = "16:10",
                durationSeconds = 970,
                teacherName = "Prof. Arvind Deshmukh",
                uploadedDateLabel = "05 Dec 2026",
                orderIndex = 1
            ),
            VideoLecture(
                id = "lec_orgn_1",
                subjectId = "organon",
                subjectName = "Organon of Medicine",
                chapterNumber = 1,
                chapterTitle = "Aphorisms 1 - 16",
                title = "Mission of the Physician & Dynamic Vital Force",
                youtubeVideoId = "uBGl2BujkPQ",
                durationLabel = "19:30",
                durationSeconds = 1170,
                teacherName = "Dr. Kavita Nair",
                uploadedDateLabel = "06 Dec 2026",
                orderIndex = 1
            ),
            VideoLecture(
                id = "lec_matm_1",
                subjectId = "materia_medica",
                subjectName = "Homoeopathic Materia Medica",
                chapterNumber = 1,
                chapterTitle = "Polychrest Remedies",
                title = "Nux Vomica vs Pulsatilla: Constitutional Comparison",
                youtubeVideoId = "X9ZZ6tcxArI",
                durationLabel = "22:10",
                durationSeconds = 1330,
                teacherName = "Dr. S. K. Chatterjee",
                uploadedDateLabel = "09 Dec 2026",
                orderIndex = 1
            )
        )

        fun initialLectureProgress() = listOf(
            LectureProgress(
                id = "lec_anat_1",
                lectureId = "lec_anat_1",
                subjectId = "anatomy",
                positionSeconds = 680,
                completed = true,
                playbackSpeed = 1.25
            ),
            LectureProgress(
                id = "lec_anat_2",
                lectureId = "lec_anat_2",
                subjectId = "anatomy",
                positionSeconds = 365,
                completed = false,
                playbackSpeed = 1.0
            ),
            LectureProgress(
                id = "lec_phys_1",
                lectureId = "lec_phys_1",
                subjectId = "physiology",
                positionSeconds = 635,
                completed = true,
                playbackSpeed = 1.5
            )
        )

        fun initialMaterials() = listOf(
            StudyMaterial(
                id = "mat_anat_1",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 1,
                chapterTitle = "General Anatomy",
                title = "General Anatomy 3D Illustrated Atlas & Notes (PDF)",
                category = "PDF_NOTES",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "4.8 MB",
                allowDownload = true,
                teacherName = "Dr. Raghav Sharma",
                uploadedDateLabel = "02 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_anat_2",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 2,
                chapterTitle = "Upper Limb",
                title = "Upper Limb High-Yield Clinical Questions & Diagrams",
                category = "IMPORTANT_QUESTIONS",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "2.4 MB",
                allowDownload = true,
                teacherName = "Dr. Raghav Sharma",
                uploadedDateLabel = "05 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_anat_3",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 3,
                chapterTitle = "Thorax",
                title = "Thorax Dissection Hall Practical Manual",
                category = "PRACTICAL_NOTES",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "3.1 MB",
                allowDownload = true,
                teacherName = "Dr. Raghav Sharma",
                uploadedDateLabel = "08 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_phys_1",
                subjectId = "physiology",
                subjectName = "Physiology",
                chapterNumber = 1,
                chapterTitle = "Cardiovascular System",
                title = "Haematology & ECG Practical Lab Workbook",
                category = "PRACTICAL_NOTES",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "3.6 MB",
                allowDownload = true,
                teacherName = "Dr. Meera Kulkarni",
                uploadedDateLabel = "04 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_orgn_1",
                subjectId = "organon",
                subjectName = "Organon of Medicine",
                chapterNumber = 2,
                chapterTitle = "Susceptibility & Miasms",
                title = "University Previous 10 Years Solved Question Bank",
                category = "PYQ",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "5.4 MB",
                allowDownload = true,
                teacherName = "Dr. Kavita Nair",
                uploadedDateLabel = "06 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_phar_1",
                subjectId = "pharmacy",
                subjectName = "Homoeopathic Pharmacy",
                chapterNumber = 3,
                chapterTitle = "Pharmacopoeia Standards",
                title = "HPI Reference Compendium & Vehicle Ratio Tables",
                category = "REFERENCE",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "6.2 MB",
                allowDownload = false,
                teacherName = "Prof. Arvind Deshmukh",
                uploadedDateLabel = "07 Dec 2026"
            ),
            StudyMaterial(
                id = "mat_matm_1",
                subjectId = "materia_medica",
                subjectName = "Homoeopathic Materia Medica",
                chapterNumber = 1,
                chapterTitle = "Polychrest Remedies",
                title = "Keynote Repertory & Modalities Quick Revision Sheet",
                category = "ADDITIONAL",
                driveUrl = "https://drive.google.com/drive/my-drive",
                fileSizeLabel = "1.9 MB",
                allowDownload = true,
                teacherName = "Dr. S. K. Chatterjee",
                uploadedDateLabel = "09 Dec 2026"
            )
        )

        fun initialAttendance(): List<AttendanceRecord> {
            val specs = listOf(
                Triple(1, "PRESENT", "Anatomy"),
                Triple(2, "PRESENT", "Physiology"),
                Triple(3, "PRESENT", "Organon of Medicine"),
                Triple(4, "ABSENT", "Anatomy"),
                Triple(5, "PRESENT", "Homoeopathic Pharmacy"),
                Triple(6, "HOLIDAY", ""),
                Triple(7, "PRESENT", "Homoeopathic Materia Medica"),
                Triple(8, "PRESENT", "Anatomy"),
                Triple(9, "PRESENT", "Physiology"),
                Triple(10, "PRESENT", "Organon of Medicine"),
                Triple(11, "PRESENT", "Homoeopathic Pharmacy"),
                Triple(12, "ABSENT", "Physiology"),
                Triple(13, "HOLIDAY", ""),
                Triple(14, "PRESENT", "Anatomy"),
                Triple(15, "PRESENT", "Homoeopathic Materia Medica"),
                Triple(16, "PRESENT", "Anatomy"),
                Triple(17, "PRESENT", "Organon of Medicine"),
                Triple(18, "ABSENT", "Homoeopathic Pharmacy"),
                Triple(19, "PRESENT", "Physiology"),
                Triple(20, "HOLIDAY", ""),
                Triple(21, "PRESENT", "Homoeopathic Materia Medica"),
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
                    subjectId = subject.lowercase().replace(" ", "_"),
                    subjectName = subject,
                    markedBy = if (status == "HOLIDAY") "Campus Calendar" else "Dr. Raghav Sharma"
                )
            }
        }

        fun initialHomework(): List<HomeworkAssignment> {
            val nowMs = System.currentTimeMillis()
            return listOf(
                HomeworkAssignment(
                    id = "hw_anat_1",
                    subjectId = "anatomy",
                    subjectName = "Anatomy",
                    title = "Brachial Plexus & Clinical Nerve Injuries",
                    questions = listOf(
                        "1. Explain the formation of the brachial plexus with a labeled schematic diagram.",
                        "2. Differentiate between Erb's palsy and Klumpke's paralysis with anatomical root levels.",
                        "3. List all branches arising from the posterior cord and their muscular innervation."
                    ),
                    assignedDateLabel = "09 Dec 2026",
                    deadlineLabel = "15 Dec 2026",
                    deadlineEpochMs = nowMs + 86400000L * 6,
                    isNewlyAssigned = true,
                    teacherName = "Dr. Raghav Sharma",
                    submissionEnabled = true
                ),
                HomeworkAssignment(
                    id = "hw_orgn_1",
                    subjectId = "organon",
                    subjectName = "Organon of Medicine",
                    title = "Aphorisms 1-10 Analytical Essay",
                    questions = listOf(
                        "1. Summarize Hahnemann's concept of the highest ideal of cure in Aphorism 2.",
                        "2. How does Aphorism 9 define the spirit-like Vital Force in health and disease?"
                    ),
                    assignedDateLabel = "05 Dec 2026",
                    deadlineLabel = "13 Dec 2026",
                    deadlineEpochMs = nowMs + 86400000L * 4,
                    isNewlyAssigned = false,
                    teacherName = "Dr. Kavita Nair",
                    submissionEnabled = true
                ),
                HomeworkAssignment(
                    id = "hw_phys_1",
                    subjectId = "physiology",
                    subjectName = "Physiology",
                    title = "Cardiac Cycle Pressure-Volume Loop Analysis",
                    questions = listOf(
                        "1. Draw and explain the four phases of the left ventricular pressure-volume loop.",
                        "2. Correlate S1 and S2 heart sounds with valve closure events on an ECG."
                    ),
                    assignedDateLabel = "02 Dec 2026",
                    deadlineLabel = "08 Dec 2026",
                    deadlineEpochMs = nowMs - 86400000L,
                    isNewlyAssigned = false,
                    teacherName = "Dr. Meera Kulkarni",
                    submissionEnabled = true
                ),
                HomeworkAssignment(
                    id = "hw_phar_1",
                    subjectId = "pharmacy",
                    subjectName = "Homoeopathic Pharmacy",
                    title = "50 Millesimal (LM) Scale Preparation Protocol",
                    questions = listOf(
                        "1. Outline trituration up to 3C followed by liquid dilution steps for LM1 potency.",
                        "2. Compare dilution ratios between Decimal, Centesimal, and LM scales."
                    ),
                    assignedDateLabel = "29 Nov 2026",
                    deadlineLabel = "04 Dec 2026",
                    deadlineEpochMs = nowMs - 86400000L * 4,
                    isNewlyAssigned = false,
                    teacherName = "Prof. Arvind Deshmukh",
                    submissionEnabled = true
                )
            )
        }

        fun initialSubmissions() = listOf(
            HomeworkSubmission(
                id = "hw_phys_1",
                homeworkId = "hw_phys_1",
                answerText = "Phase 1: Isovolumetric contraction follows mitral valve closure (S1). Phase 2: Ventricular ejection opens the aortic valve. Phase 3: Isovolumetric relaxation begins at aortic valve closure (S2). Phase 4: Ventricular filling occurs during diastole.",
                status = "REVIEWED",
                teacherFeedback = "Excellent precision on valve closure correlation! Keep including neat phase labels."
            )
        )

        fun initialExams() = listOf(
            Examination(
                id = "exam_anat_live",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                title = "Internal Assessment II: Upper Limb & Thorax",
                dateLabel = "09 Dec 2026",
                startTimeLabel = "LIVE NOW",
                durationMinutes = 45,
                instructions = "30 clinical MCQs. Keep a stable internet connection and complete within the countdown timer.",
                examUrl = "https://forms.google.com/",
                status = "ACTIVE",
                teacherName = "Dr. Raghav Sharma"
            ),
            Examination(
                id = "exam_phys_up",
                subjectId = "physiology",
                subjectName = "Physiology",
                title = "Cardiovascular & Respiratory Unit Test",
                dateLabel = "15 Dec 2026",
                startTimeLabel = "10:30 AM",
                durationMinutes = 60,
                instructions = "Covers cardiac cycle, ECG wave interpretation, and alveolar ventilation-perfusion mechanics.",
                examUrl = "https://forms.google.com/",
                status = "UPCOMING",
                teacherName = "Dr. Meera Kulkarni"
            ),
            Examination(
                id = "exam_matm_up",
                subjectId = "materia_medica",
                subjectName = "Homoeopathic Materia Medica",
                title = "Polychrest Remedies Clinical Viva",
                dateLabel = "19 Dec 2026",
                startTimeLabel = "02:00 PM",
                durationMinutes = 40,
                instructions = "Comparative drug picture case scenarios covering Nux Vomica, Pulsatilla, Sulphur, and Lycopodium.",
                examUrl = "https://forms.google.com/",
                status = "UPCOMING",
                teacherName = "Dr. S. K. Chatterjee"
            ),
            Examination(
                id = "exam_orgn_done",
                subjectId = "organon",
                subjectName = "Organon of Medicine",
                title = "Mid-Semester Philosophy Assessment",
                dateLabel = "01 Dec 2026",
                startTimeLabel = "09:00 AM",
                durationMinutes = 60,
                instructions = "Completed examination. Review your chapter-wise breakdown in the Results dashboard.",
                examUrl = "https://forms.google.com/",
                status = "COMPLETED",
                teacherName = "Dr. Kavita Nair"
            )
        )

        fun initialResults() = listOf(
            ExamResult(
                id = "res_anat_1",
                examId = "exam_anat_mid",
                examTitle = "Anatomy Unit Evaluation",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 1,
                chapterTitle = "General Anatomy",
                marksObtained = 8.0,
                maxMarks = 10.0,
                previousMarksPercent = 70.0,
                examDateLabel = "02 Dec 2026",
                remarks = "Strong conceptual clarity in tissue classification"
            ),
            ExamResult(
                id = "res_anat_2",
                examId = "exam_anat_mid",
                examTitle = "Anatomy Unit Evaluation",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 2,
                chapterTitle = "Upper Limb",
                marksObtained = 6.0,
                maxMarks = 10.0,
                previousMarksPercent = 54.0,
                examDateLabel = "02 Dec 2026",
                remarks = "Revise brachial plexus root injuries & diagrams"
            ),
            ExamResult(
                id = "res_anat_3",
                examId = "exam_anat_mid",
                examTitle = "Anatomy Unit Evaluation",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                chapterNumber = 3,
                chapterTitle = "Thorax",
                marksObtained = 9.0,
                maxMarks = 10.0,
                previousMarksPercent = 78.0,
                examDateLabel = "02 Dec 2026",
                remarks = "Outstanding mediastinum & pericardium diagram"
            ),
            ExamResult(
                id = "res_phys_1",
                examId = "exam_phys_mid",
                examTitle = "Physiology Assessment I",
                subjectId = "physiology",
                subjectName = "Physiology",
                chapterNumber = 1,
                chapterTitle = "Cardiovascular System",
                marksObtained = 8.5,
                maxMarks = 10.0,
                previousMarksPercent = 74.0,
                examDateLabel = "04 Dec 2026",
                remarks = "Accurate ECG & Starling law explanation"
            ),
            ExamResult(
                id = "res_orgn_1",
                examId = "exam_orgn_done",
                examTitle = "Mid-Semester Philosophy Assessment",
                subjectId = "organon",
                subjectName = "Organon of Medicine",
                chapterNumber = 1,
                chapterTitle = "Aphorisms 1 - 16",
                marksObtained = 9.2,
                maxMarks = 10.0,
                previousMarksPercent = 82.0,
                examDateLabel = "01 Dec 2026",
                remarks = "Well-cited aphorisms with clinical linkage"
            ),
            ExamResult(
                id = "res_phar_1",
                examId = "exam_phar_mid",
                examTitle = "Pharmacy Practical & Theory",
                subjectId = "pharmacy",
                subjectName = "Homoeopathic Pharmacy",
                chapterNumber = 1,
                chapterTitle = "Potentization & Scales",
                marksObtained = 8.0,
                maxMarks = 10.0,
                previousMarksPercent = 71.0,
                examDateLabel = "05 Dec 2026",
                remarks = "Clean LM scale calculations"
            ),
            ExamResult(
                id = "res_matm_1",
                examId = "exam_matm_mid",
                examTitle = "Materia Medica Viva",
                subjectId = "materia_medica",
                subjectName = "Homoeopathic Materia Medica",
                chapterNumber = 1,
                chapterTitle = "Polychrest Remedies",
                marksObtained = 7.0,
                maxMarks = 10.0,
                previousMarksPercent = 62.0,
                examDateLabel = "06 Dec 2026",
                remarks = "Practice thermal modality differentiation"
            )
        )

        fun initialImprovementPlans() = listOf(
            ImprovementPlan(
                id = "plan_anat",
                subjectId = "anatomy",
                subjectName = "Anatomy",
                focusChapters = listOf("Upper Limb", "Thorax", "Abdomen"),
                teacherMessage = "Focus more on diagrams and practice important anatomical questions regularly. Pay special attention to brachial plexus root-level clinical correlations.",
                suggestedActivities = listOf(
                    "Draw and label the Brachial Plexus 3 times this week",
                    "Review Upper Limb clinical case PDF in Study Materials",
                    "Complete Lecture 2 on Upper Limb nerve supply"
                ),
                targetScorePercent = 88,
                currentScorePercent = 76,
                priority = "HIGH",
                teacherName = "Dr. Raghav Sharma"
            ),
            ImprovementPlan(
                id = "plan_matm",
                subjectId = "materia_medica",
                subjectName = "Homoeopathic Materia Medica",
                focusChapters = listOf("Polychrest Remedies", "Thermal Modalities"),
                teacherMessage = "Build comparative flashcards contrasting thermal modalities and mental generals between Nux Vomica, Pulsatilla, and Sulphur.",
                suggestedActivities = listOf(
                    "Create 10 remedy comparison cards before next viva",
                    "Revise Keynote Repertory quick sheet daily for 15 mins"
                ),
                targetScorePercent = 85,
                currentScorePercent = 70,
                priority = "MEDIUM",
                teacherName = "Dr. S. K. Chatterjee"
            ),
            ImprovementPlan(
                id = "plan_phys",
                subjectId = "physiology",
                subjectName = "Physiology",
                focusChapters = listOf("Respiratory Mechanics"),
                teacherMessage = "Great consistency in Cardiovascular Physiology! Next focus on Oxygen-Haemoglobin dissociation curve shifts.",
                suggestedActivities = listOf(
                    "Watch Respiratory Physiology Lecture 2",
                    "Solve 15 Bohr effect MCQs from Lab Workbook"
                ),
                targetScorePercent = 92,
                currentScorePercent = 85,
                priority = "LOW",
                teacherName = "Dr. Meera Kulkarni"
            )
        )

        fun initialNotifications() = listOf(
            CampusNotification(
                id = "notif_1",
                title = "Live Exam Active: Anatomy Assessment II",
                body = "Your 45-minute Anatomy Internal Assessment II is now live. Open Examinations and tap START EXAM.",
                category = "EXAM",
                read = false,
                senderName = "Dr. Raghav Sharma",
                dateLabel = "5m ago"
            ),
            CampusNotification(
                id = "notif_2",
                title = "New Homework: Brachial Plexus & Nerve Injuries",
                body = "3 clinical questions assigned. Online submission is open until 15 Dec 2026.",
                category = "HOMEWORK",
                read = false,
                senderName = "Dr. Raghav Sharma",
                dateLabel = "1h ago"
            ),
            CampusNotification(
                id = "notif_3",
                title = "Chapter-wise Results Published",
                body = "Your Anatomy, Physiology, Organon & Materia Medica analytics and trend charts are live.",
                category = "RESULT",
                read = false,
                senderName = "Examination Cell",
                dateLabel = "4h ago"
            ),
            CampusNotification(
                id = "notif_4",
                title = "New Improvement Plan Received",
                body = "Dr. Raghav Sharma shared recommended focus chapters for Anatomy (Upper Limb, Thorax, Abdomen).",
                category = "IMPROVEMENT",
                read = false,
                senderName = "Dr. Raghav Sharma",
                dateLabel = "Yesterday"
            ),
            CampusNotification(
                id = "notif_5",
                title = "New Video Lecture Uploaded",
                body = "Homoeopathic Materia Medica: Nux Vomica vs Pulsatilla Constitutional Comparison (22:10).",
                category = "LECTURE",
                read = true,
                senderName = "Dr. S. K. Chatterjee",
                dateLabel = "2d ago"
            ),
            CampusNotification(
                id = "notif_6",
                title = "Attendance Updated for December",
                body = "Your attendance has been verified at 84% across 19 working days.",
                category = "ATTENDANCE",
                read = true,
                senderName = "Academic Registrar",
                dateLabel = "3d ago"
            )
        )

        fun initialAnnouncements() = listOf(
            Announcement(
                id = "ann_1",
                title = "Winter Clinical Practical Viva Schedule Published",
                body = "Semester 3 Anatomy Dissection & Physiology Practical Viva sessions begin on 18 Dec 2026 at 09:00 AM. Carry your certified lab records and student ID.",
                category = "EXAM",
                authorName = "Office of the Academic Dean",
                dateLabel = "09 Dec 2026",
                pinned = true
            ),
            Announcement(
                id = "ann_2",
                title = "Google Drive Digital Library Expanded",
                body = "Updated University Previous 10 Years Solved Question Banks for Organon of Medicine and Homoeopathic Pharmacy are now live in Study Materials.",
                category = "ACADEMIC",
                authorName = "Dr. Kavita Nair",
                dateLabel = "07 Dec 2026",
                pinned = false
            ),
            Announcement(
                id = "ann_3",
                title = "National Homoeopathic Clinical Symposium 2026",
                body = "Register with your semester coordinator to attend the live holographic anatomy demonstration and clinical case seminar on 22 Dec.",
                category = "GENERAL",
                authorName = "Student Welfare Council",
                dateLabel = "04 Dec 2026",
                pinned = false
            )
        )
    }
}
