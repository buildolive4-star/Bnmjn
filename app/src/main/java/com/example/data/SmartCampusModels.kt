package com.example.data

data class StudentProfile(
    val id: String = "student_041",
    val userId: String = "student_041",
    val displayName: String = "Aarav Sharma",
    val studentCode: String = "SC-2026-041",
    val email: String = "aarav.sharma@smartcampus.edu",
    val course: String = "BHMS (Homoeopathic Medicine)",
    val semester: String = "Semester 3",
    val collegeName: String = "National Homoeopathic Medical College",
    val phone: String = "+91 98765 43210",
    val avatarUrl: String = "",
    val role: String = "student",
    val notifyLectures: Boolean = true,
    val notifyHomework: Boolean = true,
    val notifyExams: Boolean = true,
    val notifyAnnouncements: Boolean = true,
    val privacyShowActivity: Boolean = true
)

data class Subject(
    val id: String = "",
    val teacherId: String = "",
    val name: String = "",
    val code: String = "",
    val description: String = "",
    val teacherName: String = "",
    val accentHex: String = "#00E5FF",
    val chapterCount: Long = 0L
)

data class VideoLecture(
    val id: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val chapterNumber: Long = 1L,
    val chapterTitle: String = "",
    val title: String = "",
    val youtubeVideoId: String = "",
    val durationLabel: String = "",
    val durationSeconds: Long = 600L,
    val teacherName: String = "",
    val uploadedDateLabel: String = "",
    val orderIndex: Long = 0L
) {
    val thumbnailUrl: String
        get() = "https://img.youtube.com/vi/$youtubeVideoId/hqdefault.jpg"
}

data class LectureProgress(
    val id: String = "",
    val lectureId: String = "",
    val subjectId: String = "",
    val positionSeconds: Long = 0L,
    val completed: Boolean = false,
    val playbackSpeed: Double = 1.0
)

enum class MaterialCategory(val label: String) {
    PDF_NOTES("PDF Notes"),
    IMPORTANT_QUESTIONS("Important Qs"),
    PYQ("Previous Year Qs"),
    PRACTICAL_NOTES("Practical Notes"),
    REFERENCE("Reference"),
    ADDITIONAL("Additional");

    companion object {
        fun fromRaw(raw: String): MaterialCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PDF_NOTES
    }
}

data class StudyMaterial(
    val id: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val chapterNumber: Long = 1L,
    val chapterTitle: String = "",
    val title: String = "",
    val category: String = "PDF_NOTES",
    val driveUrl: String = "",
    val fileSizeLabel: String = "",
    val allowDownload: Boolean = true,
    val teacherName: String = "",
    val uploadedDateLabel: String = ""
) {
    val categoryEnum: MaterialCategory get() = MaterialCategory.fromRaw(category)
}

enum class AttendanceStatus(val label: String) {
    PRESENT("Present"),
    ABSENT("Absent"),
    HOLIDAY("Holiday"),
    NOT_UPDATED("Not Updated");

    companion object {
        fun fromRaw(raw: String): AttendanceStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NOT_UPDATED
    }
}

data class AttendanceRecord(
    val id: String = "",
    val dateIso: String = "",
    val monthKey: String = "",
    val dayOfMonth: Long = 1L,
    val status: String = "NOT_UPDATED",
    val subjectId: String = "",
    val subjectName: String = "",
    val markedBy: String = "",
    val remarks: String = ""
) {
    val statusEnum: AttendanceStatus get() = AttendanceStatus.fromRaw(status)
}

enum class HomeworkDisplayStatus(val label: String) {
    NEW("New"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    OVERDUE("Overdue")
}

data class HomeworkAssignment(
    val id: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val title: String = "",
    val questions: List<String> = emptyList(),
    val assignedDateLabel: String = "",
    val deadlineLabel: String = "",
    val deadlineEpochMs: Long = 0L,
    val isNewlyAssigned: Boolean = false,
    val teacherName: String = "",
    val submissionEnabled: Boolean = true
)

data class HomeworkSubmission(
    val id: String = "",
    val homeworkId: String = "",
    val answerText: String = "",
    val status: String = "SUBMITTED",
    val teacherFeedback: String = ""
)

enum class ExamStatus(val label: String) {
    UPCOMING("Upcoming"),
    ACTIVE("Active"),
    COMPLETED("Completed");

    companion object {
        fun fromRaw(raw: String): ExamStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UPCOMING
    }
}

data class Examination(
    val id: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val title: String = "",
    val dateLabel: String = "",
    val startTimeLabel: String = "",
    val durationMinutes: Long = 60L,
    val instructions: String = "",
    val examUrl: String = "",
    val status: String = "UPCOMING",
    val teacherName: String = ""
) {
    val statusEnum: ExamStatus get() = ExamStatus.fromRaw(status)
}

data class ExamResult(
    val id: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val chapterNumber: Long = 1L,
    val chapterTitle: String = "",
    val marksObtained: Double = 0.0,
    val maxMarks: Double = 10.0,
    val previousMarksPercent: Double = 0.0,
    val examDateLabel: String = "",
    val remarks: String = ""
) {
    val percentage: Float
        get() = if (maxMarks > 0.0) ((marksObtained / maxMarks) * 100.0).toFloat().coerceIn(0f, 100f) else 0f
}

enum class PlanPriority(val label: String) {
    HIGH("High Priority"),
    MEDIUM("Focus Area"),
    LOW("Maintain");

    companion object {
        fun fromRaw(raw: String): PlanPriority =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEDIUM
    }
}

data class ImprovementPlan(
    val id: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val focusChapters: List<String> = emptyList(),
    val teacherMessage: String = "",
    val suggestedActivities: List<String> = emptyList(),
    val targetScorePercent: Long = 85L,
    val currentScorePercent: Long = 65L,
    val priority: String = "MEDIUM",
    val teacherName: String = ""
) {
    val priorityEnum: PlanPriority get() = PlanPriority.fromRaw(priority)
}

enum class NotificationCategory(val label: String) {
    LECTURE("Lectures"),
    MATERIAL("Materials"),
    HOMEWORK("Homework"),
    EXAM("Exams"),
    RESULT("Results"),
    ATTENDANCE("Attendance"),
    IMPROVEMENT("Improvement"),
    ANNOUNCEMENT("Announcements");

    companion object {
        fun fromRaw(raw: String): NotificationCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ANNOUNCEMENT
    }
}

data class CampusNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "ANNOUNCEMENT",
    val read: Boolean = false,
    val senderName: String = "",
    val dateLabel: String = ""
) {
    val categoryEnum: NotificationCategory get() = NotificationCategory.fromRaw(category)
}

data class Announcement(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "GENERAL",
    val authorName: String = "",
    val dateLabel: String = "",
    val pinned: Boolean = false
)

data class RecentActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val tag: String,
    val dateLabel: String,
    val targetRoute: String
)
