package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.dto.request.customer.CustomerRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.customer.CustomerResponse;
import com.example.hoangyenbakery.repository.CustomerRepository;
import com.example.hoangyenbakery.service.CustomerService;
import com.nimbusds.openid.connect.sdk.claims.Address;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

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

    @Override
    @Transactional
    public ServiceResult<CustomerResponse> createCustomer(CustomerRequest request) {

        if (request.getPhone() == null || request.getPhone().isBlank()) {
            return new ServiceResult<>(false, "Phone number is required", null);
        }
        if (request.getFullName() == null || request.getFullName().isBlank()) {
            return new ServiceResult<>(false, "Full name is required", null);
        }

        Customer customer = Customer.builder()
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .birthday(request.getBirthday())
                .loyaltyPoints(request.getLoyaltyPoints() != null ? request.getLoyaltyPoints() : 0)
                .memberLevel(request.getMemberLevel() != null ? request.getMemberLevel() : "Bronze")
                .isDeleted(false)
                .build();
        customer = customerRepository.save(customer);

        CustomerResponse response = CustomerResponse.builder()
                .customerId(customer.getCustomerId())
                .fullName(customer.getFullName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .birthday(customer.getBirthday())
                .loyaltyPoints(customer.getLoyaltyPoints())
                .memberLevel(customer.getMemberLevel())
                .build();

        return new ServiceResult<>(true, "Customer created successfully", response);
    }

    @Override
    @Transactional
    public ServiceResult<CustomerResponse> updateCustomer(Long id, CustomerRequest request) {

        Optional<Customer> optionalCustomer = customerRepository.findByCustomerIdAndIsDeletedFalse(id);
        if (optionalCustomer.isEmpty()) {
            return new ServiceResult<>(false, "Customer not found", null);
        }

        Customer customer = optionalCustomer.get();

        if (request.getPhone() == null || request.getPhone().isEmpty()) {
            return new ServiceResult<>(false, "Phone is empty", null);
        }
        if (request.getFullName() == null || request.getFullName().isEmpty()) {
            return new ServiceResult<>(false, "Full name is empty", null);
        }

        customer.setFullName(request.getFullName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        customer.setBirthday(request.getBirthday());
        customer.setLoyaltyPoints(request.getLoyaltyPoints());
        customer.setMemberLevel(request.getMemberLevel());
        customerRepository.save(customer);

        CustomerResponse response = new CustomerResponse();
        response.setCustomerId(customer.getCustomerId());
        response.setFullName(customer.getFullName());
        response.setPhone(customer.getPhone());
        response.setEmail(customer.getEmail());
        response.setBirthday(customer.getBirthday());
        response.setLoyaltyPoints(customer.getLoyaltyPoints());
        response.setMemberLevel(customer.getMemberLevel());

        return new ServiceResult<>(true, "Customer updated successfully", response);
    }

    @Transactional
    public ServiceResult<Void> deleteCustomer(Long id) {
        Optional<Customer> optionalCustomer = customerRepository.findByCustomerIdAndIsDeletedFalse(id);
        if (optionalCustomer.isEmpty()) {
            return new ServiceResult<>(false, "Customer not found", null);
        }

        Customer customer = optionalCustomer.get();
        customer.setIsDeleted(true);
        customerRepository.save(customer);

        return new ServiceResult<>(true, "Customer deleted successfully", null);
    }

    @Override
    public ServiceResult<Customer> addCustomer(Customer customer) {
        return null;
    }

    @Override
    public ServiceResult<Customer> updateCustomer(Customer customer) {
         return null;
    }
    public ServiceResult<Customer> deleteCustomer(Customer customer) {
        return null;
    }
    @Override
    public ServiceResult<Customer> getCustomerById(Long id) {
        return null;
    }

    @Override
    public ServiceResult<Customer> getAllCustomer() {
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
