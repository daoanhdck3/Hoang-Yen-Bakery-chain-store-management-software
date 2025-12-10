package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.PreOrder;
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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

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
    public void updateCustomerAfterPayment(Long customerId, BigDecimal discountAmount,
                                           Order order, PreOrder preOrder) {

        if (customerId == null) {
            ServiceResult.fail("404", "CustomerId is null");
            return;
        }

        Customer customer = customerRepository.findById(customerId).orElse(null);
        if (customer == null) {
            ServiceResult.fail("404", "Customer not found");
            return;
        }

        // Chuẩn hóa điểm hiện tại (tránh null)
        int currentPoints = customer.getLoyaltyPoints() == null
                ? 0
                : customer.getLoyaltyPoints();

        // Lấy tổng tiền
        BigDecimal totalAmount = (order != null)
                ? order.getTotalAmount()
                : preOrder.getTotalAmount();

        // Điểm earned sau đơn hàng (100đ = 1 điểm)
        int earnedPoints = totalAmount
                .divide(new BigDecimal("100"), RoundingMode.DOWN)
                .intValue();

        // Điểm bị trừ (nếu có discount)
        int spentPoints = 0;
        if (discountAmount != null) {
            spentPoints = discountAmount
                    .divide(new BigDecimal("100"), RoundingMode.DOWN)
                    .intValue();
        }

        // Tổng điểm mới = điểm cũ + điểm mới - điểm trừ
        int newTotalPoints = currentPoints + earnedPoints - spentPoints;
        if (newTotalPoints < 0) newTotalPoints = 0;

        // Cập nhật điểm
        customer.setLoyaltyPoints(newTotalPoints);
        customer.setUpdatedAt(LocalDateTime.now());

        // Cập nhật hạng
        if (newTotalPoints >= 100000) {
            customer.setMemberLevel(String.valueOf(DIAMOND));
        } else if (newTotalPoints >= 50000) {
            customer.setMemberLevel(String.valueOf(GOLD));
        } else if (newTotalPoints >= 20000) {
            customer.setMemberLevel(String.valueOf(SILVER));
        } else {
            customer.setMemberLevel(String.valueOf(STANDARD));
        }

        customerRepository.save(customer);

        ServiceResult.success(
                customer,
                "Payment completed. Earned " + earnedPoints +
                        ", Used " + spentPoints +
                        " points. Total = " + newTotalPoints
        );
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
    public ServiceResult<List<Customer>> searchCustomerByPhone(String phone) {
        List<Customer> customer = customerRepository.searchByPhone(phone);
        return ServiceResult.success(customer, "Get Customer Success");
    }

    @Override
    public ServiceResult<Customer> getCustomerByAddress(Address address) {
        return null;
    }
}
