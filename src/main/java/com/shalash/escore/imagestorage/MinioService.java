package com.shalash.escore.imagestorage;

import io.minio.*;
import java.io.InputStream;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.bucket.name}")
    private String bucketName;

    public MinioService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    public String uploadFile(MultipartFile file) throws Exception {
        String objectName = generateUniqueName() + cleanFilename(Objects.requireNonNull(file.getOriginalFilename()));

        // Check if the bucket exists; if not, create it
        boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!found) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }

        // Upload the file
        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, inputStream.available(), -1)
                    .contentType(file.getContentType())
                    .build()
            );
        }
        return "/api/files/download/" + objectName;
    }

    public InputStream downloadFile(String objectName) throws Exception {
        return minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(objectName).build());
    }

    private String generateUniqueName() {
        // Generate a random UUID (Universally Unique Identifier)
        UUID uuid = UUID.randomUUID();
        // Convert the UUID to a string and return it
        return uuid.toString();
    }

    private String cleanFilename(String filename) {
        // Find the last dot in the filename to separate the extension
        int dotIndex = filename.lastIndexOf('.');

        if (dotIndex == -1) {
            return ""; // If there's no dot (extension), return an empty string or handle as needed
        }
        // Separate the filename and extension
        String name = filename.substring(0, dotIndex);
        String ext = filename.substring(dotIndex);

        // Remove all non-letter characters
        String cleanedName = name.replaceAll("[^a-zA-Z]", "");

        // Return the cleaned filename with its extension
        return cleanedName + ext;
    }

    // In MinioService.java
    public void deleteFile(String objectName) throws Exception {
        minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
    }
}
