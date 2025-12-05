package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Branch;
import com.example.hoangyenbakery.entity.dto.request.BranchCreateReq;
import com.example.hoangyenbakery.entity.dto.request.BranchUpdateReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public interface BranchService {
    ServiceResult<Page<Branch>> getAllBranches(int page, int size);
    ServiceResult<Branch> getBranchById(Long branchId);
    ServiceResult<Branch> getBranchCurrent();
    ServiceResult<Branch> getBranchByBranchName(String branchName);
    ServiceResult<Branch> createNewBranch(BranchCreateReq request);
    ServiceResult<Branch> updateBranch(Long branchId, BranchUpdateReq request);
    ServiceResult<Branch> deleteBranch(Long branchId);
}
