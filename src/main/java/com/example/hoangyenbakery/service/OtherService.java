package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.UomConversion;
import com.example.hoangyenbakery.entity.dto.request.CreateNewAccDTO;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateMinOfStockForMaterialReq;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateMinOfStockForProductReq;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateUom;
import com.example.hoangyenbakery.entity.dto.response.BranchDTO;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;

import java.util.List;

public interface OtherService {
    ServiceResult<UomConversion> updateUom(Long uomId, UpdateUom updateUom);
    ServiceResult<Boolean> deleteUom(Long uomId);
    ServiceResult<CreateNewAccDTO> createNewAcc(CreateNewAccDTO createNewAccDTO);
    ServiceResult<List<UpdateMinOfStockForProductReq>> updateMinOfStockForProduct(List<UpdateMinOfStockForProductReq> updateMinOfStockForProductReq);
    ServiceResult<List<UpdateMinOfStockForMaterialReq>> updateMinOfStockForMaterial(List<UpdateMinOfStockForMaterialReq> updateMinOfStockForMaterialReq);
    ServiceResult<List<BranchDTO>> getAllBranches();
    ServiceResult<BranchDTO> updateAllBranch(long branchId,BranchDTO branchDTO);
}
