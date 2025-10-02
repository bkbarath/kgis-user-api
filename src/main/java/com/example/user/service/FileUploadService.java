package com.example.user.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {
    String uploadFileToGoogleDrive(MultipartFile file, String folderName, Boolean isImage);
}
