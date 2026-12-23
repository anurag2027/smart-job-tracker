package com.jobtracker.dto.request;

import com.jobtracker.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record JobApplicationRequest(
        @NotBlank(message = "Company is required")
        @Size(max = 150, message = "Company must be at most 150 characters")
        String company,

        @NotBlank(message = "Role is required")
        @Size(max = 150, message = "Role must be at most 150 characters")
        String role,

        @Size(max = 120, message = "Location must be at most 120 characters")
        String location,

        ApplicationStatus status,

        @Size(max = 500, message = "Job URL must be at most 500 characters")
        String jobUrl,

        @Size(max = 120, message = "Salary range must be at most 120 characters")
        String salaryRange,

        LocalDate appliedDate,

        String notes,

        Long resumeId,

        LocalDate interviewDate,

        LocalTime interviewTime,

        Boolean reminderEnabled,

        @Size(max = 4000, message = "Reminder message must be at most 4000 characters")
        String reminderMessage
) {
}
