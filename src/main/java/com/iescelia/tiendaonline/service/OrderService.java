package com.iescelia.tiendaonline.service;

import com.iescelia.tiendaonline.dto.OrderForm;
import com.iescelia.tiendaonline.dto.OrderItemForm;
import com.iescelia.tiendaonline.dto.OrderResponse;
import com.iescelia.tiendaonline.dto.OrderSummaryResponse;
import com.iescelia.tiendaonline.entity.AppUser;
import com.iescelia.tiendaonline.entity.Order;
import com.iescelia.tiendaonline.entity.OrderItem;
import com.iescelia.tiendaonline.entity.Product;
import com.iescelia.tiendaonline.enums.OrderStatus;
import com.iescelia.tiendaonline.enums.RoleName;
import com.iescelia.tiendaonline.exception.InsufficientStockException;
import com.iescelia.tiendaonline.exception.InvalidOperationException;
import com.iescelia.tiendaonline.exception.ResourceNotFoundException;
import com.iescelia.tiendaonline.mapper.OrderMapper;
import com.iescelia.tiendaonline.repository.AppUserRepository;
import com.iescelia.tiendaonline.repository.OrderRepository;
import com.iescelia.tiendaonline.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AppUserRepository userRepository;
    private final OrderMapper orderMapper;

    @PreAuthorize("hasAnyRole('GESTOR', 'ADMIN')")
    public Page<OrderSummaryResponse> findAll(Pageable pageable) {
        Pageable newestFirst = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("createdAt").descending());
        return orderRepository.findAll(newestFirst).map(orderMapper::toSummary);
    }

    public Page<OrderSummaryResponse> findMine(String username, Pageable pageable) {
        AppUser user = getUserOrThrow(username);
        Pageable unsorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), unsorted)
                .map(orderMapper::toSummary);
    }

    public OrderResponse findById(Long id, String username) {
        AppUser user = getUserOrThrow(username);
        Order order = orderRepository.findWithDetailsById(id)
                .orElseThrow(() -> orderNotFound(id));
        ensureCanAccess(order, user);
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse create(OrderForm form, String username) {
        AppUser user = getUserOrThrow(username);
        Map<Long, Integer> quantities = groupQuantities(form);

        List<Product> products = productRepository.findAllByIdForUpdate(quantities.keySet());
        if (products.size() != quantities.size()) {
            throw new ResourceNotFoundException("Alguno de los productos del pedido ya no existe");
        }

        Order order = new Order();
        order.setUser(user);
        for (Product product : products) {
            order.addItem(sellProduct(product, quantities.get(product.getId())));
        }
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancel(Long id, String username) {
        AppUser user = getUserOrThrow(username);
        Order order = getOrderForUpdate(id);
        ensureCanAccess(order, user);
        ensureStatus(order, OrderStatus.PENDING, "Solo se pueden cancelar pedidos pendientes");

        restoreStock(order);
        order.setStatus(OrderStatus.CANCELLED);
        return orderMapper.toResponse(order);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('GESTOR', 'ADMIN')")
    public OrderResponse confirm(Long id) {
        Order order = getOrderForUpdate(id);
        ensureStatus(order, OrderStatus.PENDING, "Solo se pueden confirmar pedidos pendientes");
        order.setStatus(OrderStatus.CONFIRMED);
        return orderMapper.toResponse(order);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('GESTOR', 'ADMIN')")
    public OrderResponse ship(Long id) {
        Order order = getOrderForUpdate(id);
        ensureStatus(order, OrderStatus.CONFIRMED, "Solo se pueden enviar pedidos confirmados");
        order.setStatus(OrderStatus.SHIPPED);
        return orderMapper.toResponse(order);
    }

    private Map<Long, Integer> groupQuantities(OrderForm form) {
        Map<Long, Integer> quantities = new HashMap<>();
        for (OrderItemForm item : form.getItems()) {
            int current = quantities.getOrDefault(item.getProductId(), 0);
            quantities.put(item.getProductId(), Math.addExact(current, item.getQuantity()));
        }
        return quantities;
    }

    private OrderItem sellProduct(Product product, int quantity) {
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(
                    "No hay stock suficiente de '%s'".formatted(product.getName()));
        }
        product.setStock(product.getStock() - quantity);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());
        return item;
    }

    private void restoreStock(Order order) {
        List<Long> productIds = order.getItems().stream()
                .map(item -> item.getProduct().getId())
                .toList();
        // Bloquea los productos antes de modificar su stock
        productRepository.findAllByIdForUpdate(productIds);

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
        }
    }

    private void ensureCanAccess(Order order, AppUser user) {
        boolean isOwner = order.getUser().getId().equals(user.getId());
        boolean isStaff = user.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.GESTOR
                        || role.getName() == RoleName.ADMIN);
        if (!isOwner && !isStaff) {
            throw orderNotFound(order.getId());
        }
    }

    private void ensureStatus(Order order, OrderStatus expected, String message) {
        if (order.getStatus() != expected) {
            throw new InvalidOperationException(message);
        }
    }

    private Order getOrderForUpdate(Long id) {
        return orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> orderNotFound(id));
    }

    private AppUser getUserOrThrow(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El usuario '%s' no existe".formatted(username)));
    }

    private ResourceNotFoundException orderNotFound(Long id) {
        return new ResourceNotFoundException("El pedido con id %d no existe".formatted(id));
    }
}