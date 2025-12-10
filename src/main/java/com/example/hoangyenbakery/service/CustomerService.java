package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.PreOrder;
import com.example.hoangyenbakery.entity.dto.request.customer.CustomerRequest;
import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.customer.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.nimbusds.openid.connect.sdk.claims.Address;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public interface CustomerService {
    ServiceResult<Page<CustomerResponse>> getCustomerList(Pageable pageable);

    ServiceResult<CustomerResponse> createCustomer(CustomerRequest request);

    ServiceResult<CustomerResponse> updateCustomer(Long id, CustomerRequest request);

    void updateCustomerAfterPayment(Long customerId, BigDecimal discountAmount, Order order, PreOrder preOrder);

    ServiceResult<Void> deleteCustomer(Long id);
    ServiceResult<Customer> addCustomer(Customer customer);
    ServiceResult<Customer> updateCustomer(Customer customer);
    ServiceResult<Customer> deleteCustomer(Customer customer);
    ServiceResult<Customer> getAllCustomer();
    ServiceResult<Customer> getCustomerById(Long id);
    ServiceResult<Customer> getCustomerByName(String name);
    ServiceResult<Customer> getCustomerByEmail(String email);
    ServiceResult<Customer> getCustomerByPhone(String phone);
    ServiceResult<List<Customer>> searchCustomerByPhone(String phone);
    ServiceResult<Customer> getCustomerByAddress(Address address);
}
