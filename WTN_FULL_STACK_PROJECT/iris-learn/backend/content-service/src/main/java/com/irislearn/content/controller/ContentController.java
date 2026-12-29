package com.irislearn.content.controller;

import com.irislearn.content.entity.CourseContent;
import com.irislearn.content.repository.ContentRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/content")
@Tag(name = "Content", description = "Video Uploads, HTTP Range Streaming, PDFs & Learning Materials")
public class ContentController {

    private static final Set<String> ALLOWED_EXT = Set.of("mp4", "webm", "mov", "pdf", "doc", "docx", "ppt", "pptx", "txt", "java", "zip");

    private final ContentRepository repo;
    private final Path storageDir;

    public ContentController(ContentRepository repo,
                             @Value("${iris.storage.content-dir:./storage/content}") String dir) {
        this.repo = repo;
        this.storageDir = Path.of(dir).toAbsolutePath().normalize();
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<?> upload(
            @RequestParam Long courseId,
            @RequestParam(required = false) Long moduleId,
            @RequestParam(required = false) Long lessonId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(defaultValue = "VIDEO") String contentType,
            @RequestParam(defaultValue = "1") int orderIndex,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal com.irislearn.content.security.SecurityConfig.CurrentUser user) throws IOException {

        if (file.isEmpty() || file.getOriginalFilename() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is required"));
        }
        String cleanOriginal = Path.of(file.getOriginalFilename()).getFileName().toString();
        int dot = cleanOriginal.lastIndexOf('.');
        String ext = dot >= 0 ? cleanOriginal.substring(dot + 1).toLowerCase() : "";
        if (!ALLOWED_EXT.contains(ext)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Disallowed file extension: " + ext));
        }

        Files.createDirectories(storageDir);
        String stored = "c" + courseId + "-" + UUID.randomUUID() + "." + ext;
        Path target = storageDir.resolve(stored).normalize();
        if (!target.startsWith(storageDir)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid file path"));
        }
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        CourseContent cc = new CourseContent();
        cc.setCourseId(courseId);
        cc.setModuleId(moduleId);
        cc.setLessonId(lessonId);
        cc.setOwnerInstructorId(user.userId());
        cc.setTitle(title.trim());
        cc.setDescription(description);
        cc.setContentType(contentType.toUpperCase());
        cc.setOriginalFilename(cleanOriginal);
        cc.setStoredFilename(stored);
        cc.setStoragePath(target.toString());
        cc.setMimeType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        cc.setFileSizeBytes(file.getSize());
        cc.setOrderIndex(orderIndex);

        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(repo.save(cc)));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Map<String, Object>>> listByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(repo.findByCourseIdOrderByOrderIndexAsc(courseId).stream().map(this::toDto).toList());
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
        CourseContent cc = repo.findById(id).orElse(null);
        if (cc == null) return ResponseEntity.notFound().build();
        Path file = Path.of(cc.getStoragePath()).normalize();
        if (!file.startsWith(storageDir) || !Files.exists(file)) return ResponseEntity.notFound().build();
        Resource res = new UrlResource(file.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(cc.getMimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + cc.getOriginalFilename() + "\"")
                .body(res);
    }

    @GetMapping("/stream/{id}")
    public ResponseEntity<Resource> stream(@PathVariable Long id,
                                           @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader)
            throws IOException {
        CourseContent cc = repo.findById(id).orElse(null);
        if (cc == null) return ResponseEntity.notFound().build();
        Path file = Path.of(cc.getStoragePath()).normalize();
        if (!file.startsWith(storageDir) || !Files.exists(file)) return ResponseEntity.notFound().build();

        long fileLength = Files.size(file);
        long start = 0;
        long end = fileLength - 1;
        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            String[] parts = rangeHeader.substring(6).split("-");
            start = Long.parseLong(parts[0]);
            if (parts.length > 1 && !parts[1].isBlank()) {
                end = Math.min(Long.parseLong(parts[1]), fileLength - 1);
            }
        }
        long chunkLen = end - start + 1;
        RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r");
        raf.seek(start);
        byte[] data = new byte[(int) Math.min(chunkLen, 1024 * 1024 * 2)];
        int read = raf.read(data);
        raf.close();
        if (read < 0) read = 0;
        long actualEnd = start + read - 1;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(cc.getMimeType()));
        headers.set("Accept-Ranges", "bytes");
        headers.set("Content-Range", "bytes " + start + "-" + actualEnd + "/" + fileLength);
        headers.setContentLength(read);

        return ResponseEntity.status(rangeHeader != null ? HttpStatus.PARTIAL_CONTENT : HttpStatus.OK)
                .headers(headers)
                .body(new InputStreamResource(new ByteArrayInputStream(data, 0, read)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal com.irislearn.content.security.SecurityConfig.CurrentUser user)
            throws IOException {
        CourseContent cc = repo.findById(id).orElse(null);
        if (cc == null) return ResponseEntity.notFound().build();
        if (!user.hasRole("ROLE_ADMIN") && !cc.getOwnerInstructorId().equals(user.userId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Path file = Path.of(cc.getStoragePath()).normalize();
        if (file.startsWith(storageDir)) Files.deleteIfExists(file);
        repo.delete(cc);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toDto(CourseContent cc) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", cc.getId());
        m.put("courseId", cc.getCourseId());
        m.put("moduleId", cc.getModuleId());
        m.put("lessonId", cc.getLessonId());
        m.put("title", cc.getTitle());
        m.put("description", cc.getDescription());
        m.put("contentType", cc.getContentType());
        m.put("originalFilename", cc.getOriginalFilename());
        m.put("mimeType", cc.getMimeType());
        m.put("fileSizeBytes", cc.getFileSizeBytes());
        m.put("orderIndex", cc.getOrderIndex());
        m.put("downloadUrl", "/api/content/download/" + cc.getId());
        m.put("streamUrl", "/api/content/stream/" + cc.getId());
        m.put("createdAt", cc.getCreatedAt());
        return m;
    }
}
