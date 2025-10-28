package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.nimbusds.openid.connect.sdk.claims.Address;
import org.springframework.stereotype.Service;

@Service
public interface CustomerService {
    ServiceResult<Customer> addCustomer(Customer customer);
    ServiceResult<Customer> updateCustomer(Customer customer);
    ServiceResult<Customer> deleteCustomer(Customer customer);
    ServiceResult<Customer> getAllCustomer();
    ServiceResult<Customer> getCustomerById(Long id);
    ServiceResult<Customer> getCustomerByName(String name);
    ServiceResult<Customer> getCustomerByEmail(String email);
    ServiceResult<Customer> getCustomerByPhone(String phone);
    ServiceResult<Customer> getCustomerByAddress(Address address);
}
