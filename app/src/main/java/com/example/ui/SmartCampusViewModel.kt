package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Announcement
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.CampusNotification
import com.example.data.ExamResult
import com.example.data.ExamStatus
import com.example.data.Examination
import com.example.data.HomeworkAssignment
import com.example.data.HomeworkDisplayStatus
import com.example.data.HomeworkSubmission
import com.example.data.ImprovementPlan
import com.example.data.LectureProgress
import com.example.data.RecentActivityItem
import com.example.data.SmartCampusRepository
import com.example.data.StudentProfile
import com.example.data.StudyMaterial
import com.example.data.Subject
import com.example.data.VideoLecture
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AttendanceSummary(
    val totalWorkingDays: Int = 0,
    val presentDays: Int = 0,
    val absentDays: Int = 0,
    val holidayDays: Int = 0,
    val notUpdatedDays: Int = 0,
    val percentage: Float = 0f,
    val subjectWisePercentages: Map<String, Pair<Int, Int>> = emptyMap()
)

data class HomeworkItemUi(
    val assignment: HomeworkAssignment,
    val submission: HomeworkSubmission?,
    val status: HomeworkDisplayStatus
)

data class ResultsSummary(
    val totalExams: Int = 0,
    val averagePercent: Float = 0f,
    val highestPercent: Float = 0f,
    val improvementPercent: Float = 0f,
    val subjectAverages: Map<String, Float> = emptyMap(),
    val strongChapters: List<ExamResult> = emptyList(),
    val weakChapters: List<ExamResult> = emptyList()
)

data class SmartCampusUiState(
    val isLoading: Boolean = false,
    val bannerMessage: String? = null,
    val profile: StudentProfile? = null,
    val subjects: List<Subject> = emptyList(),
    val lectures: List<VideoLecture> = emptyList(),
    val lectureProgressMap: Map<String, LectureProgress> = emptyMap(),
    val materials: List<StudyMaterial> = emptyList(),
    val attendance: List<AttendanceRecord> = emptyList(),
    val attendanceSummary: AttendanceSummary = AttendanceSummary(),
    val homeworkItems: List<HomeworkItemUi> = emptyList(),
    val pendingHomeworkCount: Int = 0,
    val completedHomeworkCount: Int = 0,
    val exams: List<Examination> = emptyList(),
    val upcomingExamsCount: Int = 0,
    val completedExamsCount: Int = 0,
    val latestExamStatus: String = "Live: Physics & Zoology",
    val results: List<ExamResult> = emptyList(),
    val resultsSummary: ResultsSummary = ResultsSummary(),
    val overallProgressPercent: Float = 0f,
    val improvementPlans: List<ImprovementPlan> = emptyList(),
    val notifications: List<CampusNotification> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val announcements: List<Announcement> = emptyList(),
    val recentActivity: List<RecentActivityItem> = emptyList()
)

class SmartCampusViewModel(
    private val repository: SmartCampusRepository = SmartCampusRepository()
) : ViewModel() {

    private val _bannerMessage = MutableStateFlow<String?>(null)

    private val coreAcademicFlow = combine(
        repository.profile,
        repository.subjects,
        repository.lectures,
        repository.lectureProgress,
        repository.materials
    ) { profile, subjects, lectures, progress, materials ->
        CoreAcademicBundle(profile, subjects, lectures, progress, materials)
    }

    private val tasksAndExamsFlow = combine(
        repository.attendance,
        repository.homework,
        repository.submissions,
        repository.exams,
        repository.results
    ) { attendance, homework, submissions, exams, results ->
        TasksAndExamsBundle(attendance, homework, submissions, exams, results)
    }

    private val commsFlow = combine(
        repository.improvementPlans,
        repository.notifications,
        repository.announcements,
        _bannerMessage
    ) { plans, notifications, announcements, banner ->
        CommsBundle(plans, notifications, announcements, banner)
    }

    val uiState: StateFlow<SmartCampusUiState> = combine(
        coreAcademicFlow,
        tasksAndExamsFlow,
        commsFlow
    ) { core, tasks, comms ->
        buildUiState(core, tasks, comms)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SmartCampusUiState(isLoading = false)
    )

    private fun buildUiState(
        core: CoreAcademicBundle,
        tasks: TasksAndExamsBundle,
        comms: CommsBundle
    ): SmartCampusUiState {
        val progressMap = core.progress.associateBy { it.lectureId }
        val sortedLectures = core.lectures.sortedWith(
            compareBy<VideoLecture> { it.subjectName }.thenBy { it.chapterNumber }.thenBy { it.orderIndex }
        )

        val present = tasks.attendance.count { it.statusEnum == AttendanceStatus.PRESENT }
        val absent = tasks.attendance.count { it.statusEnum == AttendanceStatus.ABSENT }
        val holiday = tasks.attendance.count { it.statusEnum == AttendanceStatus.HOLIDAY }
        val notUpdated = tasks.attendance.count { it.statusEnum == AttendanceStatus.NOT_UPDATED }
        val workingDays = present + absent
        val attPercent = if (workingDays > 0) (present * 100f) / workingDays else 0f
        val subjectWiseAtt = tasks.attendance
            .filter { it.subjectName.isNotBlank() && (it.statusEnum == AttendanceStatus.PRESENT || it.statusEnum == AttendanceStatus.ABSENT) }
            .groupBy { it.subjectName }
            .mapValues { (_, list) ->
                list.count { it.statusEnum == AttendanceStatus.PRESENT } to list.size
            }
        val attendanceSummary = AttendanceSummary(
            totalWorkingDays = workingDays,
            presentDays = present,
            absentDays = absent,
            holidayDays = holiday,
            notUpdatedDays = notUpdated,
            percentage = attPercent,
            subjectWisePercentages = subjectWiseAtt
        )

        val nowMs = System.currentTimeMillis()
        val subMap = tasks.submissions.associateBy { it.homeworkId }
        val homeworkUiList = tasks.homework.map { hw ->
            val sub = subMap[hw.id]
            val status = when {
                sub != null -> HomeworkDisplayStatus.COMPLETED
                hw.deadlineEpochMs in 1 until nowMs -> HomeworkDisplayStatus.OVERDUE
                hw.isNewlyAssigned -> HomeworkDisplayStatus.NEW
                else -> HomeworkDisplayStatus.PENDING
            }
            HomeworkItemUi(hw, sub, status)
        }.sortedBy {
            when (it.status) {
                HomeworkDisplayStatus.OVERDUE -> 0
                HomeworkDisplayStatus.NEW -> 1
                HomeworkDisplayStatus.PENDING -> 2
                HomeworkDisplayStatus.COMPLETED -> 3
            }
        }
        val completedHw = homeworkUiList.count { it.status == HomeworkDisplayStatus.COMPLETED }
        val pendingHw = homeworkUiList.size - completedHw

        val upcomingExams = tasks.exams.count { it.statusEnum == ExamStatus.UPCOMING || it.statusEnum == ExamStatus.ACTIVE }
        val completedExams = tasks.exams.count { it.statusEnum == ExamStatus.COMPLETED }
        val activeExam = tasks.exams.firstOrNull { it.statusEnum == ExamStatus.ACTIVE }
        val latestExamStatus = when {
            activeExam != null -> "Live: ${activeExam.subjectName}"
            upcomingExams > 0 -> "$upcomingExams scheduled"
            completedExams > 0 -> "$completedExams completed"
            else -> "No exams scheduled"
        }

        val uniqueExams = tasks.results.map { it.examId }.distinct().size
        val avgPct = if (tasks.results.isNotEmpty()) tasks.results.map { it.percentage }.average().toFloat() else 0f
        val maxPct = tasks.results.maxOfOrNull { it.percentage } ?: 0f
        val prevComparisons = tasks.results.filter { it.previousMarksPercent > 0.0 }
        val improvementPct = if (prevComparisons.isNotEmpty()) {
            prevComparisons.map { it.percentage - it.previousMarksPercent.toFloat() }.average().toFloat()
        } else 0f
        val subjectAverages = tasks.results.groupBy { it.subjectName }
            .mapValues { (_, list) -> list.map { it.percentage }.average().toFloat() }
        val strongChapters = tasks.results.filter { it.percentage >= 80f }.sortedByDescending { it.percentage }
        val weakChapters = tasks.results.filter { it.percentage < 75f }.sortedBy { it.percentage }
        val resultsSummary = ResultsSummary(
            totalExams = uniqueExams,
            averagePercent = avgPct,
            highestPercent = maxPct,
            improvementPercent = improvementPct,
            subjectAverages = subjectAverages,
            strongChapters = strongChapters,
            weakChapters = weakChapters
        )

        val lectureCompletionRatio = if (sortedLectures.isNotEmpty()) {
            sortedLectures.count { progressMap[it.id]?.completed == true } * 100f / sortedLectures.size
        } else 0f
        val hwCompletionRatio = if (homeworkUiList.isNotEmpty()) {
            completedHw * 100f / homeworkUiList.size
        } else 0f
        val overallProgress = listOf(avgPct, attPercent, (lectureCompletionRatio + hwCompletionRatio) / 2f)
            .filter { it > 0f }
            .average()
            .toFloat()
            .takeIf { !it.isNaN() } ?: 0f

        val unreadCount = comms.notifications.count { !it.read }
        val sortedAnnouncements = comms.announcements.sortedByDescending { it.pinned }

        val recentActivity = buildList {
            activeExam?.let {
                add(RecentActivityItem("act_ex_${it.id}", it.title, "${it.subjectName} • ${it.durationMinutes} min", "LIVE EXAM", it.startTimeLabel, "exams"))
            }
            sortedLectures.lastOrNull()?.let {
                add(RecentActivityItem("act_lec_${it.id}", it.title, "${it.subjectName} • ${it.teacherName}", "LECTURE", it.uploadedDateLabel, "learning"))
            }
            homeworkUiList.firstOrNull { it.status != HomeworkDisplayStatus.COMPLETED }?.let {
                add(RecentActivityItem("act_hw_${it.assignment.id}", it.assignment.title, "${it.assignment.subjectName} • Due ${it.assignment.deadlineLabel}", "HOMEWORK", it.assignment.assignedDateLabel, "homework"))
            }
            sortedAnnouncements.firstOrNull()?.let {
                add(RecentActivityItem("act_ann_${it.id}", it.title, it.authorName, "ANNOUNCEMENT", it.dateLabel, "notifications"))
            }
        }

        return SmartCampusUiState(
            isLoading = false,
            bannerMessage = comms.bannerMessage,
            profile = core.profile,
            subjects = core.subjects,
            lectures = sortedLectures,
            lectureProgressMap = progressMap,
            materials = core.materials.sortedWith(compareBy<StudyMaterial> { it.subjectName }.thenBy { it.chapterNumber }),
            attendance = tasks.attendance.sortedBy { it.dayOfMonth },
            attendanceSummary = attendanceSummary,
            homeworkItems = homeworkUiList,
            pendingHomeworkCount = pendingHw,
            completedHomeworkCount = completedHw,
            exams = tasks.exams,
            upcomingExamsCount = upcomingExams,
            completedExamsCount = completedExams,
            latestExamStatus = latestExamStatus,
            results = tasks.results.sortedWith(compareBy<ExamResult> { it.subjectName }.thenBy { it.chapterNumber }),
            resultsSummary = resultsSummary,
            overallProgressPercent = overallProgress,
            improvementPlans = comms.plans,
            notifications = comms.notifications,
            unreadNotificationCount = unreadCount,
            announcements = sortedAnnouncements,
            recentActivity = recentActivity
        )
    }

    fun dismissBanner() {
        _bannerMessage.value = null
    }

    fun saveLectureProgress(
        lectureId: String,
        subjectId: String,
        positionSeconds: Long,
        completed: Boolean,
        playbackSpeed: Double
    ) {
        repository.saveLectureProgress(lectureId, subjectId, positionSeconds, completed, playbackSpeed)
    }

    fun submitHomework(homeworkId: String, answerText: String) {
        repository.submitHomework(homeworkId, answerText)
        _bannerMessage.value = "Homework answer submitted!"
    }

    fun markNotificationRead(notificationId: String) {
        repository.markNotificationRead(notificationId)
    }

    fun markAllNotificationsRead() {
        repository.markAllNotificationsRead()
        _bannerMessage.value = "All notifications marked as read"
    }

    fun updateProfile(
        displayName: String,
        course: String,
        semester: String,
        collegeName: String,
        phone: String
    ) {
        repository.updateProfile(displayName, course, semester, collegeName, phone)
        _bannerMessage.value = "Profile details updated!"
    }

    fun updatePreferences(
        notifyLectures: Boolean,
        notifyHomework: Boolean,
        notifyExams: Boolean,
        notifyAnnouncements: Boolean,
        privacyShowActivity: Boolean
    ) {
        repository.updatePreferences(
            notifyLectures = notifyLectures,
            notifyHomework = notifyHomework,
            notifyExams = notifyExams,
            notifyAnnouncements = notifyAnnouncements,
            privacyShowActivity = privacyShowActivity
        )
    }

    fun resetPrototype() {
        repository.resetPrototypeData()
        _bannerMessage.value = "Prototype demo session reset!"
    }

    private data class CoreAcademicBundle(
        val profile: StudentProfile,
        val subjects: List<Subject>,
        val lectures: List<VideoLecture>,
        val progress: List<LectureProgress>,
        val materials: List<StudyMaterial>
    )

    private data class TasksAndExamsBundle(
        val attendance: List<AttendanceRecord>,
        val homework: List<HomeworkAssignment>,
        val submissions: List<HomeworkSubmission>,
        val exams: List<Examination>,
        val results: List<ExamResult>
    )

    private data class CommsBundle(
        val plans: List<ImprovementPlan>,
        val notifications: List<CampusNotification>,
        val announcements: List<Announcement>,
        val bannerMessage: String?
    )
}
