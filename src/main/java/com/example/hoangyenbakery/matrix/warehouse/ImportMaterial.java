package com.example.hoangyenbakery.matrix.warehouse;

import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import org.springframework.stereotype.Component;

/**
 * quản lý nhập nguyên liệu
 * */
@Component("IMPORT_MATERIAL")
public class ImportMaterial implements ApprovalActionHandler {
    @Override
    public void onApproved(Long recordId) {

    }

    @Override
    public void onRejected(Long recordId) {

    }
}
