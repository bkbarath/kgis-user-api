package com.example.user.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class GoogleDriveConfig {

  @Value("${credentials.g-drive}")
  private String credentialsFilePath;

  @Value("${credentials.parent-folder-id}")
  private String parentFolderId;

  private static String credentialsFile;
  private static String parentFolder;

  @PostConstruct
  public void init() throws IOException {

    credentialsFile = credentialsFilePath;
    parentFolder = parentFolderId;
  }

  public static String getCredentialsFilePath() {
    return credentialsFile;
  }

  public static String getParentFolderId() {
    return parentFolder;
  }
}
