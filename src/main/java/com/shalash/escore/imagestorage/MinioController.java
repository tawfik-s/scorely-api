package com.shalash.escore.imagestorage;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class MinioController {

    @Autowired
    private MinioService minioService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String objectUri = minioService.uploadFile(file);
            return ResponseEntity.ok(objectUri);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    //    @GetMapping("/download/{objectName}")
    //    public ResponseEntity<byte[]> downloadFile(@PathVariable String objectName) {
    //        try (InputStream stream = minioService.downloadFile(objectName)) {
    //            byte[] content = stream.readAllBytes();
    //            return ResponseEntity.ok()
    //                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + objectName + "\"")
    //                .contentType(MediaType.IMAGE_JPEG) // Adjust this based on your image type
    //                .body(content);
    //        } catch (Exception e) {
    //            return ResponseEntity.status(500).body(null);
    //        }
    //    }

    //    @GetMapping("/download/{objectName}")
    //    public ResponseEntity<byte[]> downloadFile(@PathVariable String objectName) {
    //        try (InputStream stream = minioService.downloadFile(objectName)) {
    //            byte[] content = stream.readAllBytes();
    //            return ResponseEntity.ok()
    //                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + objectName + "\"")
    //                .contentType(MediaType.APPLICATION_OCTET_STREAM)
    //                .body(content);
    //        } catch (Exception e) {
    //            return ResponseEntity.status(500).body(null);
    //        }
    //    }

    @GetMapping("/download/{objectName}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String objectName) {
        try (InputStream inputStream = minioService.downloadFile(objectName)) {
            byte[] content = inputStream.readAllBytes();

            // Determine the MIME type based on the file extension
            Path path = Paths.get(objectName);
            String contentType = Files.probeContentType(path);

            // Default to application/octet-stream if content type is unknown
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            // Set the Content-Disposition header to inline to suggest browser display
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + objectName + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(content);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    // In ImageController.java
    @DeleteMapping("/api/files/{objectName}")
    public ResponseEntity<Void> deleteFile(@PathVariable String objectName) {
        try {
            minioService.deleteFile(objectName);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
