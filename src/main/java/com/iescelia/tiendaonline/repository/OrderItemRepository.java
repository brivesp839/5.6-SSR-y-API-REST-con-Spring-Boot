package com.iescelia.tiendaonline.repository;
import com.iescelia.tiendaonline.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    //Para controlar si se intenta borrar un producto que aparece en un pedido
    boolean existsByProductId(Long productId);
}
