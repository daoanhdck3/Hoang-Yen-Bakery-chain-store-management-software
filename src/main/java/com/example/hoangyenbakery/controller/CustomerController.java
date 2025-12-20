package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.dto.request.customer.CustomerRequest;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.customer.CustomerResponse;
import com.example.hoangyenbakery.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CustomerResponse>>> getCustomerList(@PageableDefault(page = 0, size = 10, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
                                                                                   Pageable pageable) {

        ServiceResult<Page<CustomerResponse>> result = customerService.getCustomerList(pageable);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(@RequestBody CustomerRequest request) {
        ServiceResult<CustomerResponse> result = customerService.createCustomer(request);

        HttpStatus status = result.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST;
        return ResponseEntity
                .status(status)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerRequest request) {

        ServiceResult<CustomerResponse> result = customerService.updateCustomer(id, request);

        HttpStatus status = result.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST;
        return ResponseEntity
                .status(status)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable Long id) {
        ServiceResult<Void> result = customerService.deleteCustomer(id);

        HttpStatus status = result.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND;
        return ResponseEntity
                .status(status)
                .body(ApiResponse.success(null, result.getMessage()));
    }

    @GetMapping("/phone")
    public ResponseEntity<ApiResponse<List<Customer>>> getCustomerByPhone(@RequestParam String phone) {
        ServiceResult<List<Customer>> result = customerService.searchCustomerByPhone(phone);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
