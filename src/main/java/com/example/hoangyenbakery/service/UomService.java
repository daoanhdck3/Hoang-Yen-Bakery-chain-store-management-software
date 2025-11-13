package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UomService {
    ServiceResult<List<String>> getAllUom();
}
