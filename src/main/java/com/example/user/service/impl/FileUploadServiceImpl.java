package com.example.user.service.impl;

import com.example.user.service.FileUploadService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUploadServiceImpl implements FileUploadService {

    GoogleDriveServiceImpl googleDriveService = new GoogleDriveServiceImpl();

    @Override
    public String uploadFileToGoogleDrive(MultipartFile file, String folderName, Boolean isImage) {
        try {
            return googleDriveService.uploadFile(file, folderName, isImage);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
