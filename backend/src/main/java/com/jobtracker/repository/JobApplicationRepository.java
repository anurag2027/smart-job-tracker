package com.jobtracker.repository;

import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.entity.JobApplication;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    @Query("""
            SELECT j FROM JobApplication j
            LEFT JOIN FETCH j.resume
            WHERE j.user.id = :userId
            ORDER BY j.updatedAt DESC
            """)
    List<JobApplication> findAllByUserIdOrderByUpdatedAtDesc(@Param("userId") Long userId);

    @Query("""
            SELECT j FROM JobApplication j
            LEFT JOIN FETCH j.resume
            WHERE j.user.id = :userId
              AND (:status IS NULL OR j.status = :status)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(j.company) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(j.role) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<JobApplication> searchByUser(
            @Param("userId") Long userId,
            @Param("status") ApplicationStatus status,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("""
            SELECT j FROM JobApplication j
            JOIN FETCH j.user
            WHERE j.status = com.jobtracker.entity.ApplicationStatus.INTERVIEW
              AND j.reminderEnabled = true
              AND j.reminderSentAt IS NULL
              AND j.interviewDate IS NOT NULL
              AND (
                    j.interviewDate < :today
                    OR (j.interviewDate = :today AND COALESCE(j.interviewTime, :midnight) <= :nowTime)
                  )
            """)
    List<JobApplication> findDueInterviewReminders(
            @Param("today") LocalDate today,
            @Param("nowTime") LocalTime nowTime,
            @Param("midnight") LocalTime midnight
    );

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, ApplicationStatus status);
}
