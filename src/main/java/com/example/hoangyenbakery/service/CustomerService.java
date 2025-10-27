package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.customer.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {
    ServiceResult<Page<CustomerResponse>> getCustomerList(Pageable pageable);
}
