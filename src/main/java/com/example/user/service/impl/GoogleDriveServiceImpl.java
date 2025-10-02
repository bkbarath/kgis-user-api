package com.example.user.service.impl;

import com.example.user.config.GoogleDriveConfig;
import com.example.user.exception.DataNotFoundException;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.google.api.services.drive.model.Permission;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;

public class GoogleDriveServiceImpl {
  private static final String APPLICATION_NAME = "KGIS USER";
  private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();

  public static Drive getDriveService() throws Exception {
    final NetHttpTransport httpTransport = new NetHttpTransport();

    GoogleCredential credentials =
        GoogleCredential.fromStream(new FileInputStream(GoogleDriveConfig.getCredentialsFilePath()))
            .createScoped(Collections.singletonList(DriveScopes.DRIVE));

    return new Drive.Builder(httpTransport, JSON_FACTORY, credentials)
        .setApplicationName(APPLICATION_NAME)
        .build();
  }

  public String uploadFile(MultipartFile multipartFile, String folderName, Boolean isImage)
      throws Exception {
    Drive drive = getDriveService(); // Get authenticated Drive service

    // Get or create the folder
    String folderId = getOrCreateFolder(folderName, GoogleDriveConfig.getParentFolderId());
    // Set file metadata
    File fileMetaData = new File();
    fileMetaData.setName(multipartFile.getOriginalFilename());
    fileMetaData.setParents(Collections.singletonList(folderId));

    // Stream the file directly
    InputStreamContent mediaContent =
        new InputStreamContent(multipartFile.getContentType(), multipartFile.getInputStream());

    // Upload the file
    Drive.Files.Create request =
        drive
            .files()
            .create(fileMetaData, mediaContent)
            .setFields("id, webViewLink, webContentLink")
            .setSupportsAllDrives(true);

    // Optimize upload settings
    request
        .getMediaHttpUploader()
        .setDirectUploadEnabled(
            multipartFile.getSize() < (50 * 1024 * 1024)); // Enable direct upload for files <50MB
    request
        .getMediaHttpUploader()
        .setChunkSize(256 * 1024 * 1024); // 256MB chunk size for large files

    File uploadedFile = request.execute();

    // Make the file public asynchronously
    CompletableFuture.runAsync(
        () -> {
          try {
            makeFilePublic(drive, uploadedFile.getId());
          } catch (Exception e) {
            throw new RuntimeException(e);
          }
        });
    return Boolean.TRUE.equals(isImage)
        ? "https://lh3.googleusercontent.com/d/" + uploadedFile.getId()
        : uploadedFile.getWebContentLink();
  }

  public String updateFile(
      String fileId, MultipartFile multipartFile, String folderName, Boolean isImage)
      throws Exception {
    Boolean fileDeleted = deleteFile(fileId);

    if (Boolean.TRUE.equals(fileDeleted)) {
      return uploadFile(multipartFile, folderName, isImage);
    } else {
      throw new DataNotFoundException("File Not Found");
    }
  }

  public Boolean deleteFile(String fileId) throws Exception {
    Drive driveService = getDriveService();

    try {
      driveService.files().delete(fileId).execute();
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  private void makeFilePublic(Drive driveService, String fileId) throws Exception {
    Permission permission = new Permission();
    permission.setType("anyone"); // Anyone can access
    permission.setRole("reader"); // Read-only access

    driveService.permissions().create(fileId, permission).setFields("id").execute();
  }

  private String getOrCreateFolder(String folderName, String parentFolderId) throws Exception {
    Drive driveService = getDriveService();

    // Check if parentFolderId exists
    try {
      driveService.files().get(parentFolderId).execute();
    } catch (GoogleJsonResponseException e) {
      if (e.getStatusCode() == 404) {
        throw new RuntimeException("Parent folder not found: " + parentFolderId);
      }
    }

    String query =
        "mimeType='application/vnd.google-apps.folder' and name='"
            + folderName
            + "' and '"
            + parentFolderId
            + "' in parents";

    FileList result =
        driveService
            .files()
            .list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id, name)")
            .execute();

    if (!result.getFiles().isEmpty()) {
      return result.getFiles().get(0).getId(); // Return existing folder ID
    }

    // Create folder if not exists
    File fileMetadata = new File();
    fileMetadata.setName(folderName);
    fileMetadata.setMimeType("application/vnd.google-apps.folder");
    fileMetadata.setParents(Collections.singletonList(parentFolderId));

    File folder = driveService.files().create(fileMetadata).setFields("id").execute();

    return folder.getId();
  }
}
