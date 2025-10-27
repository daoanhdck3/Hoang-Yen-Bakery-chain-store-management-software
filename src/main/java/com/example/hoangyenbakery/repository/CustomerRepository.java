package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.dto.response.customer.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("""
        SELECT new com.example.hoangyenbakery.entity.dto.response.customer.CustomerResponse(
            o.customerId,
            o.fullName,
            o.phone,
            o.email,
            o.birthday,
            o.loyaltyPoints,
            o.memberLevel,
            o.createdAt,
            o.updatedAt,
            o.isDeleted
        )
        FROM Customer o
        ORDER BY o.createdAt DESC
    """)
    Page<CustomerResponse> getCustomerList(Pageable pageable);
}
