package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.UomConversion;
import com.example.hoangyenbakery.entity.dto.request.CreateNewAccDTO;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateUom;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;

import java.math.BigDecimal;

public interface OtherService {
    ServiceResult<UomConversion> updateUom(Long uomId, UpdateUom updateUom);
    ServiceResult<Boolean> deleteUom(Long uomId);
    ServiceResult<CreateNewAccDTO> createNewAcc(CreateNewAccDTO createNewAccDTO);
}
