package com.shopflow.repository;

import com.shopflow.entity.Order;
import com.shopflow.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);
    List<Order> findByStatut(OrderStatus statut);
    Optional<Order> findByNumeroCommande(String numeroCommande);
}
