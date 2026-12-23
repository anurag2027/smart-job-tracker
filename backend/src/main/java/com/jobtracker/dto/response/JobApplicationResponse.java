package com.jobtracker.dto.response;

import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.entity.JobApplication;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record JobApplicationResponse(
        Long id,
        String company,
        String role,
        String location,
        ApplicationStatus status,
        String jobUrl,
        String salaryRange,
        LocalDate appliedDate,
        String notes,
        Long resumeId,
        String resumeLabel,
        String resumeFilename,
        LocalDate interviewDate,
        LocalTime interviewTime,
        boolean reminderEnabled,
        String reminderMessage,
        Instant reminderSentAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static JobApplicationResponse from(JobApplication app) {
        Long resumeId = app.getResume() != null ? app.getResume().getId() : null;
        String resumeLabel = app.getResume() != null ? app.getResume().getLabel() : null;
        String resumeFilename = app.getResume() != null ? app.getResume().getOriginalFilename() : null;

        return new JobApplicationResponse(
                app.getId(),
                app.getCompany(),
                app.getRole(),
                app.getLocation(),
                app.getStatus(),
                app.getJobUrl(),
                app.getSalaryRange(),
                app.getAppliedDate(),
                app.getNotes(),
                resumeId,
                resumeLabel,
                resumeFilename,
                app.getInterviewDate(),
                app.getInterviewTime(),
                app.isReminderEnabled(),
                app.getReminderMessage(),
                app.getReminderSentAt(),
                app.getCreatedAt(),
                app.getUpdatedAt()
        );
    }
}
