package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateSupplierReq {

    private String supplierName;
    private String address;
    private String contactNumber;
    private String email;
    private LocalDate startDate;
    private LocalDate endDate;

}
