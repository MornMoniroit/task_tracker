package com.example.demo.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileServiceImpl {

    private final Path root;

    // Use constructor injection for the value
    @Autowired
    public FileServiceImpl(@Value("${file.uploadPath:./user_profile}") String uploadPath) {
        this.root = Paths.get(uploadPath).toAbsolutePath().normalize();
        try {
            // Automatically create the folder on C: drive if it doesn't exist
            Files.createDirectories(this.root);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage folder!", e);
        }
    }

    public String saveFile(MultipartFile file) {
        try {
            if (file.isEmpty()) throw new RuntimeException("Failed to store empty file.");

            // Clean filename and generate unique ID
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();

            // Security check: ensure file is not stored outside root directory
            Path destinationFile = this.root.resolve(Paths.get(filename)).normalize();

            if (!destinationFile.toAbsolutePath().startsWith(this.root)) {
                throw new RuntimeException("Cannot store file outside current directory.");
            }

            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file.", e);
        }
    }

    public Resource loadFileAsResource(String filename) {
        try {
            Path filePath = this.root.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("File not found or not readable: " + filename);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File not found: " + filename, ex);
        }
    }
}