package com.jobtracker.dto.response;

import com.jobtracker.entity.Resume;
import java.time.Instant;

public record ResumeResponse(
        Long id,
        String label,
        String originalFilename,
        String contentType,
        Long fileSizeBytes,
        Instant createdAt
) {
    public static ResumeResponse from(Resume resume) {
        return new ResumeResponse(
                resume.getId(),
                resume.getLabel(),
                resume.getOriginalFilename(),
                resume.getContentType(),
                resume.getFileSizeBytes(),
                resume.getCreatedAt()
        );
    }
}
