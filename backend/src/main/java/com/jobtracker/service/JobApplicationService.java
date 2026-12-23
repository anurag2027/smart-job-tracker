package com.jobtracker.service;

import com.jobtracker.dto.request.JobApplicationRequest;
import com.jobtracker.dto.response.DashboardSummaryResponse;
import com.jobtracker.dto.response.JobApplicationResponse;
import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.entity.JobApplication;
import com.jobtracker.entity.Resume;
import com.jobtracker.entity.User;
import com.jobtracker.repository.JobApplicationRepository;
import com.jobtracker.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final ResumeService resumeService;

    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            UserRepository userRepository,
            ResumeService resumeService
    ) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.userRepository = userRepository;
        this.resumeService = resumeService;
    }

    @Transactional(readOnly = true)
    public Page<JobApplicationResponse> list(
            String email,
            ApplicationStatus status,
            String search,
            Pageable pageable
    ) {
        User user = getUserByEmail(email);
        List<JobApplication> apps = jobApplicationRepository.findAllByUserIdOrderByUpdatedAtDesc(user.getId());

        String normalizedQuery = (search == null) ? "" : search.trim().toLowerCase();

        List<JobApplicationResponse> filtered = apps.stream()
                .filter(app -> status == null || app.getStatus() == status)
                .filter(app -> normalizedQuery.isEmpty()
                        || containsIgnoreCase(app.getCompany(), normalizedQuery)
                        || containsIgnoreCase(app.getRole(), normalizedQuery)
                        || containsIgnoreCase(app.getLocation(), normalizedQuery)
                        || (app.getResume() != null && containsIgnoreCase(app.getResume().getLabel(), normalizedQuery)))
                .map(JobApplicationResponse::from)
                .toList();

        int start = (int) pageable.getOffset();
        if (start >= filtered.size()) {
            return new PageImpl<>(List.of(), pageable, filtered.size());
        }
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    @Transactional(readOnly = true)
    public JobApplicationResponse getById(String email, Long id) {
        User user = getUserByEmail(email);
        JobApplication app = jobApplicationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Job application not found"));
        return JobApplicationResponse.from(app);
    }

    @Transactional
    public JobApplicationResponse create(String email, JobApplicationRequest request) {
        User user = getUserByEmail(email);

        JobApplication app = new JobApplication();
        app.setUser(user);
        applyRequest(app, request, user.getId());

        JobApplication saved = jobApplicationRepository.save(app);
        return JobApplicationResponse.from(saved);
    }

    @Transactional
    public JobApplicationResponse update(String email, Long id, JobApplicationRequest request) {
        User user = getUserByEmail(email);
        JobApplication app = jobApplicationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Job application not found"));

        applyRequest(app, request, user.getId());

        JobApplication saved = jobApplicationRepository.save(app);
        return JobApplicationResponse.from(saved);
    }

    @Transactional
    public void delete(String email, Long id) {
        User user = getUserByEmail(email);
        JobApplication app = jobApplicationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Job application not found"));
        jobApplicationRepository.delete(app);
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(String email) {
        User user = getUserByEmail(email);
        List<JobApplication> apps = jobApplicationRepository.findAllByUserIdOrderByUpdatedAtDesc(user.getId());

        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) {
            counts.put(s, 0L);
        }
        for (JobApplication app : apps) {
            counts.merge(app.getStatus(), 1L, Long::sum);
        }

        long total = apps.size();
        long wishlist = counts.get(ApplicationStatus.WISHLIST);
        long applied = counts.get(ApplicationStatus.APPLIED);
        long assessment = counts.get(ApplicationStatus.ASSESSMENT);
        long interview = counts.get(ApplicationStatus.INTERVIEW);
        long offer = counts.get(ApplicationStatus.OFFER);
        long rejected = counts.get(ApplicationStatus.REJECTED);

        long activeSubmitted = total - wishlist;
        long responded = assessment + interview + offer + rejected;
        double responseRatePercent = (activeSubmitted == 0)
                ? 0.0
                : Math.round((responded * 1000.0) / activeSubmitted) / 10.0;

        return new DashboardSummaryResponse(
                total,
                wishlist,
                applied,
                assessment,
                interview,
                offer,
                rejected,
                responseRatePercent
        );
    }

    private void applyRequest(JobApplication app, JobApplicationRequest request, Long userId) {
        ApplicationStatus nextStatus = request.status() != null ? request.status() : ApplicationStatus.APPLIED;

        app.setCompany(request.company().trim());
        app.setRole(request.role().trim());
        app.setLocation(trimToNull(request.location()));
        app.setStatus(nextStatus);
        app.setJobUrl(trimToNull(request.jobUrl()));
        app.setSalaryRange(trimToNull(request.salaryRange()));
        app.setAppliedDate(request.appliedDate() != null ? request.appliedDate() : LocalDate.now());
        app.setNotes(trimToNull(request.notes()));

        if (request.resumeId() != null) {
            Resume resume = resumeService.getOwnedResume(request.resumeId(), userId);
            app.setResume(resume);
        } else {
            app.setResume(null);
        }

        applyInterviewReminder(app, request, nextStatus);
    }

    private void applyInterviewReminder(
            JobApplication app,
            JobApplicationRequest request,
            ApplicationStatus nextStatus
    ) {
        boolean shouldRemind = nextStatus == ApplicationStatus.INTERVIEW
                && Boolean.TRUE.equals(request.reminderEnabled());

        if (!shouldRemind) {
            app.setReminderEnabled(false);
            app.setInterviewDate(request.interviewDate());
            app.setInterviewTime(request.interviewTime());
            app.setReminderMessage(trimToNull(request.reminderMessage()));
            app.setReminderSentAt(null);
            return;
        }

        LocalDate nextDate = request.interviewDate();
        if (nextDate == null) {
            throw new IllegalArgumentException("Interview date is required when email reminder is enabled");
        }

        LocalTime nextTime = request.interviewTime() != null ? request.interviewTime() : LocalTime.MIDNIGHT;
        String nextMessage = trimToNull(request.reminderMessage());

        boolean reminderChanged = !app.isReminderEnabled()
                || !Objects.equals(app.getInterviewDate(), nextDate)
                || !Objects.equals(app.getInterviewTime(), nextTime)
                || !Objects.equals(app.getReminderMessage(), nextMessage);

        app.setReminderEnabled(true);
        app.setInterviewDate(nextDate);
        app.setInterviewTime(nextTime);
        app.setReminderMessage(nextMessage);

        if (reminderChanged) {
            app.setReminderSentAt(null);
        }
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}
