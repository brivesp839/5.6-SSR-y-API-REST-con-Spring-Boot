package com.iescelia.tiendaonline.repository;
import com.iescelia.tiendaonline.entity.Order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    //Los pedidos de un ususario van paginados y son ordenados por fecha descendientemente
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
