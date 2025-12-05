package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Branch;
import com.example.hoangyenbakery.entity.dto.request.BranchCreateReq;
import com.example.hoangyenbakery.entity.dto.request.BranchUpdateReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.BranchStatus;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.BranchRepository;
import com.example.hoangyenbakery.service.BranchService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final GeneralService generalService;

    @Override
    public ServiceResult<Page<Branch>> getAllBranches(int page, int size) {
        Page<Branch> branches = branchRepository.findAllByIsDeletedFalse(PageRequest.of(page, size));
        return ServiceResult.success(branches,"getAllBranches");
    }

    @Override
    public ServiceResult<Branch> getBranchById(Long branchId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new NotFound("Không tìm thấy chi nhánh"));
        return ServiceResult.success(branch,"getbranchById");
    }

    @Override
    public ServiceResult<Branch> getBranchCurrent() {
        Branch branch = branchRepository.findById(generalService.getCurrentUser().getBranchId())
                .orElseThrow(() -> new NotFound("Không tìm thấy chi nhánh"));
        return ServiceResult.success(branch,"getbranchById");
    }

    @Override
    public ServiceResult<Branch> getBranchByBranchName(String branchName) {
        Branch branch = branchRepository.findByBranchNameAndIsDeletedFalse(branchName)
                .orElseThrow(() -> new NotFound("Không tìm thấy chi nhánh theo branchName"));
        return ServiceResult.success(branch,"getbranchByBranchName");
    }

    @Transactional
    @Override
    public ServiceResult<Branch> createNewBranch(BranchCreateReq request) {
        Branch branchCheck = branchRepository.findByBranchNameAndIsDeletedFalse(request.getBranchName()).orElse(null);
        if(branchCheck != null) throw new BadRequestException("Branch already exists");

        Branch branch = Branch.builder()
                .branchName(request.getBranchName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .bankName(request.getBankName())
                .bankAccountNo(request.getBankAccountNo())
                .bankAccountName(request.getBankAccountName())
                .createdAt(LocalDateTime.now())
                .status(BranchStatus.ACTIVE.toString())
                .isDeleted(false)
                .build();

        branchRepository.save(branch);
        return ServiceResult.success(branch, "Create Branch Success");
    }

    @Transactional
    @Override
    public ServiceResult<Branch> updateBranch(Long branchId, BranchUpdateReq request) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new NotFound("Không tìm thấy chi nhánh"));

        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setPhone(request.getPhone());
        branch.setBankName(request.getBankName());
        branch.setBankAccountNo(request.getBankAccountNo());
        branch.setBankAccountName(request.getBankAccountName());
        branch.setUpdatedAt(LocalDateTime.now());
        branch.setStatus(request.getBranchStatus().toString());

        branchRepository.save(branch);
        return ServiceResult.success(branch, "Update Branch Success");
    }

    @Transactional
    @Override
    public ServiceResult<Branch> deleteBranch(Long branchId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new NotFound("Không tìm thấy chi nhánh"));

        branch.setIsDeleted(true);
        branchRepository.save(branch);

        return ServiceResult.success(branch, "Delete Branch Success");
    }
}
