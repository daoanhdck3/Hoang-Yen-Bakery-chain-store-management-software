package com.example.hoangyenbakery.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface CloudinaryService {
    String getImageUrlAfterUpload(MultipartFile file) throws IOException;
    String getVideoUrlAfterUpload(MultipartFile file, String folder) throws IOException;
}
