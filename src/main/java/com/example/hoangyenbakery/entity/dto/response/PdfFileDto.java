package com.example.hoangyenbakery.entity.dto.response;

import lombok.Builder;

public class PdfFileDto {
    private byte[] data;
    private String fileName;

    public PdfFileDto(byte[] data, String fileName) {
        this.data = data;
        this.fileName = fileName;
    }

    public byte[] getData() { return data; }
    public String getFileName() { return fileName; }
}
