package com.jobtracker.service;

import com.jobtracker.dto.response.ResumeResponse;
import com.jobtracker.entity.Resume;
import com.jobtracker.entity.User;
import com.jobtracker.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class ResumeService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final Map<String, String> EXTENSION_TO_CONTENT_TYPE = Map.of(
            "pdf", "application/pdf",
            "doc", "application/msword",
            "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final ResumeRepository resumeRepository;
    private final Path baseStorageDir;

    public ResumeService(
            ResumeRepository resumeRepository,
            @Value("${app.storage.resumes-dir:uploads/resumes}") String resumesDir
    ) {
        this.resumeRepository = resumeRepository;
        this.baseStorageDir = Paths.get(resumesDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> listResumesForUser(Long userId) {
        return resumeRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(ResumeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Resume getOwnedResume(Long resumeId, Long userId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found or access denied"));
    }

    @Transactional
    public Resume uploadResume(User user, String label, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Resume file is required");
        }

        String originalFilename = sanitizeFilename(file.getOriginalFilename());
        String extension = extractExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Only PDF, DOC, and DOCX files are allowed");
        }

        String normalizedLabel = (label == null || label.isBlank())
                ? stripExtension(originalFilename)
                : label.trim();
        if (normalizedLabel.length() > 120) {
            normalizedLabel = normalizedLabel.substring(0, 120);
        }

        String storedFilename = UUID.randomUUID() + "." + extension;
        String relativeKey = "user-" + user.getId() + "/" + storedFilename;

        Path userDir = baseStorageDir.resolve("user-" + user.getId()).normalize();
        Path targetPath = userDir.resolve(storedFilename).normalize();
        if (!targetPath.startsWith(userDir)) {
            throw new IllegalArgumentException("Invalid resume storage path");
        }

        try {
            Files.createDirectories(userDir);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store resume file", ex);
        }

        Resume resume = new Resume();
        resume.setUser(user);
        resume.setLabel(normalizedLabel);
        resume.setOriginalFilename(originalFilename);
        resume.setStorageKey(relativeKey);
        resume.setContentType(resolveContentType(extension, file.getContentType()));
        resume.setFileSizeBytes(file.getSize());

        return resumeRepository.save(resume);
    }

    @Transactional(readOnly = true)
    public Resource loadResumeAsResource(Long resumeId, Long userId) {
        Resume resume = getOwnedResume(resumeId, userId);
        Path filePath = baseStorageDir.resolve(resume.getStorageKey()).normalize();

        if (!filePath.startsWith(baseStorageDir)) {
            throw new IllegalArgumentException("Invalid resume path");
        }

        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalStateException("Resume file is missing on disk");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new IllegalStateException("Failed to load resume file", ex);
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "resume.pdf";
        }
        String baseName = Paths.get(filename).getFileName().toString().replaceAll("[\\r\\n]", "_");
        return baseName.isBlank() ? "resume.pdf" : baseName;
    }

    private String extractExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String stripExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex > 0 ? filename.substring(0, dotIndex) : filename;
    }

    private String resolveContentType(String extension, String rawContentType) {
        if (rawContentType != null && !rawContentType.isBlank()) {
            return rawContentType;
        }
        return EXTENSION_TO_CONTENT_TYPE.getOrDefault(extension, "application/octet-stream");
    }
}
