package com.jobtracker.service;

import com.jobtracker.entity.JobApplication;
import com.jobtracker.repository.JobApplicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Service
public class InterviewReminderService {

    private static final Logger log = LoggerFactory.getLogger(InterviewReminderService.class);
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final JobApplicationRepository jobApplicationRepository;
    private final JavaMailSender mailSender;
    private final String fromAddress;

    public InterviewReminderService(
            JobApplicationRepository jobApplicationRepository,
            JavaMailSender mailSender,
            @Value("${app.mail.from:anurag2005coc@gmail.com}") String fromAddress
    ) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Kolkata")
    @Transactional
    public void sendDueReminders() {
        ZonedDateTime nowIst = ZonedDateTime.now(IST);
        LocalDate today = nowIst.toLocalDate();
        LocalTime nowTime = nowIst.toLocalTime().withSecond(0).withNano(0);

        List<JobApplication> dueApps = jobApplicationRepository.findDueInterviewReminders(
                today, nowTime, LocalTime.MIDNIGHT
        );

        for (JobApplication app : dueApps) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(fromAddress);
                msg.setTo(app.getUser().getEmail());
                msg.setSubject("Interview Reminder: " + app.getCompany() + " - " + app.getRole());
                msg.setText(buildBody(app));

                mailSender.send(msg);
                app.setReminderSentAt(Instant.now());
                jobApplicationRepository.save(app);
                log.info("Sent interview reminder for applicationId={}", app.getId());
            } catch (Exception ex) {
                log.error("Failed to send interview reminder for applicationId={}", app.getId(), ex);
            }
        }
    }

    private String buildBody(JobApplication app) {
        String timeText = (app.getInterviewTime() != null)
                ? app.getInterviewTime().toString() + " IST"
                : "00:00 IST";

        String customNote = (app.getReminderMessage() != null && !app.getReminderMessage().isBlank())
                ? app.getReminderMessage().trim()
                : "No extra details provided.";

        String recipientName = (app.getUser().getFullName() != null && !app.getUser().getFullName().isBlank())
                ? app.getUser().getFullName()
                : "there";

        return """
                Hi %s,

                This is your scheduled interview reminder:
                Company: %s
                Role: %s
                Date: %s
                Time: %s

                Details:
                %s
                """.formatted(
                recipientName,
                app.getCompany(),
                app.getRole(),
                app.getInterviewDate(),
                timeText,
                customNote
        );
    }
}
