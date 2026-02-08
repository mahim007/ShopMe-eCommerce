package com.mahim.shopme.order;

import com.mahim.shopme.common.entity.OrderDetail;
import com.mahim.shopme.common.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderDetailsRepository extends JpaRepository<OrderDetail, Integer> {

    @Query("select count(d) from OrderDetail d join OrderTrack t on d.order.id = t.order.id " +
            "where d.product.id = :productId " +
            "and d.order.customer.id = :customerId " +
            "and t.status = :status")
    Long countByProductAndCustomerAndOrderStatus(Integer productId, Integer customerId, OrderStatus status);
}
