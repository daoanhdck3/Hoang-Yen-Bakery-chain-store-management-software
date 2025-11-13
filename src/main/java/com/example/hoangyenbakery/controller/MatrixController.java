package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.ApprovalRequestDetail;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixRes;
import com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixDetailRes;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/matrix")
@RequiredArgsConstructor
public class MatrixController {

    private final ApproveMatrixService approveMatrixService;
    private final GeneralMatrixService generalMatrixService;

    @PostMapping
    public ResponseEntity<String> createApprovalRequest(@RequestBody ApprovalRequestDetail approvalRequestDetail
            ,Applications applications) {
//        approveMatrixService.createRequest(applications, ModuleCode.POS);
        return ResponseEntity.ok().body("Approval request created");
    }

    @PatchMapping("/approve/{requestId}")
    public ResponseEntity<String> approveRequest(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long requestId,
            @RequestParam(required = false) String comment) {

        approveMatrixService.approveRequest(requestId, comment);
        return ResponseEntity.ok("Approval request approved");
    }

    @PatchMapping("/reject/{requestId}")
    public ResponseEntity<String> rejectRequest(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long requestId,
            @RequestParam(required = false) String comment) {

        approveMatrixService.rejectRequest(requestId, comment);
        return ResponseEntity.ok("Approval request approved");
    }

    //Danh sách các yêu cầu đi (người gửi)
    @GetMapping("/outgoing")
    public ResponseEntity<ServiceResult<Page<ApprovalMatrixRes>>> listRequestSend(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<Page<ApprovalMatrixRes>> result = generalMatrixService.listRequestSend(page, size);
        return ResponseEntity.ok(result);
    }

    //Danh sách các yêu cầu đến (người duyệt)
    @GetMapping("/incoming")
    public ResponseEntity<ServiceResult<Page<ApprovalMatrixRes>>> listRequestIncoming(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<Page<ApprovalMatrixRes>> result = generalMatrixService.listRequestIncomming(page, size);
        return ResponseEntity.ok(result);
    }

    //xem chi tiết bản ghi
    @GetMapping("/view-detail/{recordId}")
    public ResponseEntity<ServiceResult<ApprovalMatrixDetailRes<?>>> viewDetails(
            @PathVariable Long recordId) {

        ServiceResult<ApprovalMatrixDetailRes<?>> result = generalMatrixService.viewDetails(recordId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search")
    public ResponseEntity<ServiceResult<ApprovalMatrixRes>> search(
            @RequestParam(required = false) String entityCode,
            @RequestParam(required = false) String ap) {

        ServiceResult<ApprovalMatrixRes> result;
        if (entityCode != null) {
            result = generalMatrixService.searchByEntityCode(entityCode);
        } else if (ap != null) {
            result = generalMatrixService.searchByApplicationCode(ap);
        } else {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(result);
    }

}
