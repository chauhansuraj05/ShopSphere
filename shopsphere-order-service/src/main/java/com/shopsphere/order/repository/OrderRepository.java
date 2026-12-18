
package com.shopsphere.order.repository;

import com.shopsphere.order.entity.CustomerOrder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByCustomerIdOrderByCreatedAtDesc(
            Long customerId
    );
}
