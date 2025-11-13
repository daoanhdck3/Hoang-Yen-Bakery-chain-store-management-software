package com.example.hoangyenbakery.matrix;


public interface ApprovalActionHandler {
    void onApproved(Long recordId);//recordId là id của bản ghi appication
    void onRejected(Long recordId);
}
