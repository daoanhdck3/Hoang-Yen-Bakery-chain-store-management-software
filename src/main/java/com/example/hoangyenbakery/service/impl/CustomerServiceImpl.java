package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.repository.CustomerRepository;
import com.example.hoangyenbakery.service.CustomerService;
import com.nimbusds.openid.connect.sdk.claims.Address;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl implements CustomerService {
    @Autowired
    private CustomerRepository customerRepository;

    @Override
    public ServiceResult<Customer> addCustomer(Customer customer) {
        return null;
    }

    @Override
    public ServiceResult<Customer> updateCustomer(Customer customer) {
        return null;
    }

    @Override
    public ServiceResult<Customer> deleteCustomer(Customer customer) {
        return null;
    }

    @Override
    public ServiceResult<Customer> getAllCustomer() {
        return null;
    }

    @Override
    public ServiceResult<Customer> getCustomerById(Long id) {
        return null;
    }

    @Override
    public ServiceResult<Customer> getCustomerByName(String name) {
        return null;
    }

    @Override
    public ServiceResult<Customer> getCustomerByEmail(String email) {
        return null;
    }

    @Override
    public ServiceResult<Customer> getCustomerByPhone(String phone) {
        Customer customer = customerRepository.findByPhone(phone).orElse(null);
        if (customer != null) {
            return ServiceResult.success(customer, "Get Customer Success");
        }else return ServiceResult.fail("Not found Customer by phone");
    }

    @Override
    public ServiceResult<Customer> getCustomerByAddress(Address address) {
        return null;
    }
}
