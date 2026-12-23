package com.jobtracker.controller;

import com.jobtracker.dto.response.ResumeResponse;
import com.jobtracker.entity.Resume;
import com.jobtracker.entity.User;
import com.jobtracker.repository.UserRepository;
import com.jobtracker.service.ResumeService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final UserRepository userRepository;

    public ResumeController(ResumeService resumeService, UserRepository userRepository) {
        this.resumeService = resumeService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<ResumeResponse>> listResumes(Authentication authentication) {
        User user = currentUser(authentication);
        return ResponseEntity.ok(resumeService.listResumesForUser(user.getId()));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeResponse> uploadResume(
            @RequestParam(value = "label", required = false) String label,
            @RequestPart("file") MultipartFile file,
            Authentication authentication
    ) {
        User user = currentUser(authentication);
        Resume saved = resumeService.uploadResume(user, label, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResumeResponse.from(saved));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = currentUser(authentication);
        Resume resume = resumeService.getOwnedResume(id, user.getId());
        Resource resource = resumeService.loadResumeAsResource(id, user.getId());

        String safeFilename = resume.getOriginalFilename().replace("\"", "_");
        MediaType mediaType = parseMediaType(resume.getContentType());

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + safeFilename + "\"")
                .body(resource);
    }

    private User currentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }


    private MediaType parseMediaType(String contentType) {
        try {
            return MediaType.parseMediaType(contentType);
        } catch (Exception ex) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
