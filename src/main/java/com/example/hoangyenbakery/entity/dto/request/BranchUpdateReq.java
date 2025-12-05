package com.example.hoangyenbakery.entity.dto.request;

import com.example.hoangyenbakery.entity.enums.BranchStatus;
import lombok.Data;

@Data
public class BranchUpdateReq {
    private String branchName;
    private String address;
    private String phone;
    private String bankName;
    private String bankAccountNo;
    private String bankAccountName;
    private BranchStatus branchStatus;
}
