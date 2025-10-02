package com.example.user.api;

import com.example.user.service.FileUploadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("file-upload")
@CrossOrigin("*")
public class FileUploadControllerApi {

    private final FileUploadService fileUploadService;

    public FileUploadControllerApi(FileUploadService fileUploadService) {
        this.fileUploadService = fileUploadService;
    }

    @PostMapping("/upload/{isImage}")
    public ResponseEntity<String> uploadFileToGoogleDrive(
            @PathVariable("isImage")
            Boolean isImage,
            @RequestPart(value = "file", required = true)
            MultipartFile file,
            @RequestParam(value = "folderName", required = true)
            String folderName) {
        return ResponseEntity.ok(fileUploadService.uploadFileToGoogleDrive(file, folderName, isImage));
    }
}
