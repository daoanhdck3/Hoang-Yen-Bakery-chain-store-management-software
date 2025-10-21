package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.ApprovalRequestDetail;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/matrix")
@RequiredArgsConstructor
public class MatrixController {

    @Autowired
    private ApproveMatrixService approveMatrixService;

    @PostMapping
    public ResponseEntity<String> createApprovalRequest(@RequestBody ApprovalRequestDetail approvalRequestDetail
            ,@RequestHeader("Authorization") String authHeader,Applications applications) {
        approveMatrixService.createRequest(applications,authHeader, ModuleCode.POS);
        return ResponseEntity.ok().body("Approval request created");
    }

    @PatchMapping("/approve/{requestId}")
    public ResponseEntity<String> approveRequest(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long requestId,
            @RequestParam(required = false) String comment) {

        approveMatrixService.approveRequest(requestId, authHeader, comment);
        return ResponseEntity.ok("Approval request approved");
    }

    @PatchMapping("/reject/{requestId}")
    public ResponseEntity<String> rejectRequest(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long requestId,
            @RequestParam(required = false) String comment) {

        approveMatrixService.rejectRequest(requestId, authHeader, comment);
        return ResponseEntity.ok("Approval request approved");
    }


}
