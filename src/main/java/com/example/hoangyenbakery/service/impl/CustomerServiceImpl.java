package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.dto.request.customer.CustomerRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.customer.CustomerResponse;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.repository.CustomerRepository;
import com.example.hoangyenbakery.service.CustomerService;
import com.nimbusds.openid.connect.sdk.claims.Address;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.example.hoangyenbakery.entity.enums.MemberLevel.*;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;

    @Override
    public ServiceResult<Page<CustomerResponse>> getCustomerList(Pageable pageable) {
        Page<CustomerResponse> customers = customerRepository.getCustomerList(pageable);
        return ServiceResult.success(customers,"Get All Customers");
    }

    @Override
    @Transactional
    public ServiceResult<CustomerResponse> createCustomer(CustomerRequest request) {

        if (request.getPhone() == null || request.getPhone().isBlank()) throw new RequestNullException("Phone is required");
        if (request.getFullName() == null || request.getFullName().isBlank()) throw new RequestNullException("Full name is required");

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

        return ServiceResult.success(response,"Customer created successfully");
    }

    @Override
    @Transactional
    public ServiceResult<CustomerResponse> updateCustomer(Long id, CustomerRequest request) {

        Customer customer = customerRepository.findByCustomerIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFound("No customer found with id " + id));

        if (request.getPhone() == null || request.getPhone().isEmpty()) throw new RequestNullException("Phone is required");
        if (request.getFullName() == null || request.getFullName().isEmpty()) throw new RequestNullException("Full name is required");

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

        return ServiceResult.success(response,"Update Customer Success");
    }

    @Override
    @Transactional
    public void updateCustomerAfterPayment(Long customerId,boolean loyalty, Order order) {

        if (customerId == null || order == null) {
            ServiceResult.fail("404", "CustomerId or Order is null");
            return;
        }

        Customer customer = customerRepository.findById(customerId)
                .orElse(null);

        if (customer == null) {
            ServiceResult.fail("404", "Customer not found");
            return;
        }

        if (loyalty) {
            customer.setLoyaltyPoints(0);
        }

        BigDecimal totalAmount = order.getTotalAmount();
        int earnedPoints = totalAmount.divide(new BigDecimal("10000")).intValue();
        if(customer.getLoyaltyPoints() == null) {
            customer.setLoyaltyPoints(customer.getLoyaltyPoints() + earnedPoints);
        }
        int newTotalPoints = customer.getLoyaltyPoints() + earnedPoints;
        customer.setLoyaltyPoints(newTotalPoints);
        customer.setUpdatedAt(LocalDateTime.now());

        if (newTotalPoints >= 1000) {
            customer.setMemberLevel(String.valueOf(DIAMOND));
        } else if (newTotalPoints >= 500) {
            customer.setMemberLevel(String.valueOf(GOLD));
        } else if (newTotalPoints >= 200) {
            customer.setMemberLevel(String.valueOf(SILVER));
        } else {
            customer.setMemberLevel(String.valueOf(STANDARD));
        }

        customerRepository.save(customer);

        ServiceResult.success(customer,
                "Payment completed. Earned " + earnedPoints + " points. Total = " + newTotalPoints);
    }

    @Transactional
    public ServiceResult<Void> deleteCustomer(Long id) {
        Customer customer = customerRepository.findByCustomerIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFound("Customer Not Found"));

        customer.setIsDeleted(true);
        customerRepository.save(customer);

        return ServiceResult.deleteSuccess("Customer deleted successfully");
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
        return ServiceResult.success(customer, "Get Customer Success");
    }

    @Override
    public ServiceResult<Customer> getCustomerByAddress(Address address) {
        return null;
    }
}
