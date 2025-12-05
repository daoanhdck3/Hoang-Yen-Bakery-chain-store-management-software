package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Branch;
import com.example.hoangyenbakery.entity.dto.request.BranchCreateReq;
import com.example.hoangyenbakery.entity.dto.request.BranchUpdateReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/branch")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Branch>>> getAllBranches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        ServiceResult<Page<Branch>> result = branchService.getAllBranches(page, size);

        return ResponseEntity.ok(
                ApiResponse.success(result.getData(), result.getMessage())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Branch>> getBranchById(@PathVariable Long id) {
        ServiceResult<Branch> result = branchService.getBranchById(id);

        return ResponseEntity.ok(
                ApiResponse.success(result.getData(), result.getMessage())
        );
    }
    @GetMapping("/current-user")
    public ResponseEntity<ApiResponse<Branch>> getBranch() {
        ServiceResult<Branch> result = branchService.getBranchCurrent();

        return ResponseEntity.ok(
                ApiResponse.success(result.getData(), result.getMessage())
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/by-name")
    public ResponseEntity<ApiResponse<Branch>> getBranchByName(@RequestParam String branchName) {
        ServiceResult<Branch> result = branchService.getBranchByBranchName(branchName);

        return ResponseEntity.ok(
                ApiResponse.success(result.getData(), result.getMessage())
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<Branch>> createBranch(
            @RequestBody BranchCreateReq request
    ) {
        ServiceResult<Branch> result = branchService.createNewBranch(request);

        return ResponseEntity.ok(
                ApiResponse.created(result.getData(), result.getMessage())
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Branch>> updateBranch(
            @PathVariable Long id,
            @RequestBody BranchUpdateReq request
    ) {
        ServiceResult<Branch> result = branchService.updateBranch(id, request);

        return ResponseEntity.ok(
                ApiResponse.success(result.getData(), result.getMessage())
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Branch>> deleteBranch(@PathVariable Long id) {
        ServiceResult<Branch> result = branchService.deleteBranch(id);

        return ResponseEntity.ok(
                ApiResponse.success(result.getData(), result.getMessage())
        );
    }
}
