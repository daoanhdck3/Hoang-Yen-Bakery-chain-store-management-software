package com.example.hoangyenbakery.utils.config;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Value("${cloudinary.cloudinary_url}")
    private String Cloundinary;

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(Cloundinary);
    }
}
