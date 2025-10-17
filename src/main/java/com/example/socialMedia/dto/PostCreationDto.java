package com.example.socialMedia.dto;

import org.springframework.web.multipart.MultipartFile;

public class PostCreationDto {
    private String caption;
    private MultipartFile imageFile;

    // Getters and Setters
    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }
}