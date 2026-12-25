package com.tmb.coworking.room;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class ImageStorageService {

    private final Path uploadPath = Paths.get("uploads/rooms");

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    public String saveImage(MultipartFile image) {

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("L'image est obligatoire");
        }

        if (!ALLOWED_CONTENT_TYPES.contains(image.getContentType())) {
            throw new IllegalArgumentException(
                    "Format d'image non autorisé. Formats acceptés : JPG, PNG, WEBP"
            );
        }

        try {
            Files.createDirectories(uploadPath);

            String originalFilename = image.getOriginalFilename();

            String extension = getExtension(originalFilename);

            String fileName =
                    UUID.randomUUID() + extension;

            Path destination = uploadPath.resolve(fileName).normalize();

            Files.copy(
                    image.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return "/uploads/rooms/" + fileName;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Erreur lors de l'enregistrement de l'image",
                    e
            );
        }
    }

    private String getExtension(String fileName) {

        if (fileName == null || !fileName.contains(".")) {
            return "";
        }

        return fileName.substring(fileName.lastIndexOf("."));
    }
}