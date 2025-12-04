package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

@Data
public class BranchUpdateReq {
    private String branchName;
    private String address;
    private String phone;
    private String bankName;
    private String bankAccountNo;
    private String bankAccountName;
}
