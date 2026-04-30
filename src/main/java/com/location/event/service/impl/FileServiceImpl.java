package com.location.event.service.impl;

import com.location.event.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Override
    public String saveFile(MultipartFile file) {

        try {
            // Utiliser le même chemin absolu que dans la configuration WebMvc
            String uploadDir = Paths.get(System.getProperty("user.dir"), "uploads").toAbsolutePath().toString();
            
            // Créer le répertoire s'il n'existe pas
            File uploadDirectory = new File(uploadDir);
            if (!uploadDirectory.exists()) {
                uploadDirectory.mkdirs();
            }

            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            File dest = new File(uploadDirectory, filename);

            file.transferTo(dest);

            return filename;

        } catch (IOException e) {
            throw new RuntimeException("Erreur upload fichier: " + e.getMessage());
        }
    }
}