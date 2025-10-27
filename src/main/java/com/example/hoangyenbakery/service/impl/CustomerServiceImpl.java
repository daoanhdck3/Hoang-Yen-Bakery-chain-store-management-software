package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.customer.CustomerResponse;
import com.example.hoangyenbakery.repository.CustomerRepository;
import com.example.hoangyenbakery.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;

    @Override
    public ServiceResult<Page<CustomerResponse>> getCustomerList(Pageable pageable){
        Page<CustomerResponse> customers = customerRepository.getCustomerList(pageable);
        if(customers.isEmpty()) return new ServiceResult<>(false, "Customer list is empty", null);
        return new ServiceResult<>(true, "Fetched customer successfully", customers);
    }


}
