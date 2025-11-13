package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.repository.UomConversionRepository;
import com.example.hoangyenbakery.service.UomService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class UomServiceImpl implements UomService {

    private final UomConversionRepository uomConversionRepository;

    @Override
    public ServiceResult<List<String>> getAllUom() {
        return ServiceResult.success(uomConversionRepository.findAllUomConversionList(),"Get All Uom");
    }
}
