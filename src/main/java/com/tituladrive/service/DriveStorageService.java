package com.tituladrive.service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import com.tituladrive.dto.DriveUploadResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class DriveStorageService {

    @Value("${app.storage.mode:local}")
    private String storageMode;

    @Value("${app.local.upload-dir:uploads}")
    private String localUploadDir;

    @Value("${google.drive.credentials.path:}")
    private String credentialsPath;

    @Value("${google.drive.folder-id:}")
    private String folderId;

    private Drive drive;

    public DriveUploadResult subirPdf(MultipartFile multipartFile, String nombreFinal) {
        if (!"drive".equalsIgnoreCase(storageMode)) {
            return guardarLocal(multipartFile, nombreFinal);
        }
        return subirPdfDrive(multipartFile, nombreFinal);
    }

    private DriveUploadResult guardarLocal(MultipartFile multipartFile, String nombreFinal) {
        try {
            Path uploadPath = Paths.get(localUploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            Path destino = uploadPath.resolve(nombreFinal).normalize();
            if (!destino.startsWith(uploadPath)) {
                throw new IllegalStateException("Nombre de archivo no permitido.");
            }

            Files.copy(multipartFile.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            String urlLocal = "/uploads/" + nombreFinal;
            return new DriveUploadResult("LOCAL-" + UUID.randomUUID(), urlLocal);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo guardar el PDF localmente: " + e.getMessage(), e);
        }
    }

    private DriveUploadResult subirPdfDrive(MultipartFile multipartFile, String nombreFinal) {
        try {
            if (drive == null) {
                drive = crearServicioDrive();
            }

            File metadata = new File();
            metadata.setName(nombreFinal);
            metadata.setParents(List.of(folderId));

            InputStreamContent mediaContent = new InputStreamContent("application/pdf", multipartFile.getInputStream());
            mediaContent.setLength(multipartFile.getSize());

            File uploadedFile = drive.files()
                    .create(metadata, mediaContent)
                    .setFields("id, webViewLink")
                    .setSupportsAllDrives(true)
                    .execute();

            return new DriveUploadResult(uploadedFile.getId(), uploadedFile.getWebViewLink());
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo subir el PDF a Google Drive: " + e.getMessage(), e);
        }
    }

    private Drive crearServicioDrive() throws Exception {
        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new FileInputStream(credentialsPath))
                .createScoped(List.of(DriveScopes.DRIVE_FILE));

        HttpRequestInitializer requestInitializer = new HttpCredentialsAdapter(credentials);

        return new Drive.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                requestInitializer
        ).setApplicationName("TitulaDrive System").build();
    }
}
