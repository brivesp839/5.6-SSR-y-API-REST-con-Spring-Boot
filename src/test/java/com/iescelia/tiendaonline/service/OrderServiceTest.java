package com.iescelia.tiendaonline.service;

import com.iescelia.tiendaonline.dto.OrderForm;
import com.iescelia.tiendaonline.dto.OrderItemForm;
import com.iescelia.tiendaonline.dto.OrderResponse;
import com.iescelia.tiendaonline.entity.AppUser;
import com.iescelia.tiendaonline.entity.Order;
import com.iescelia.tiendaonline.entity.OrderItem;
import com.iescelia.tiendaonline.entity.Product;
import com.iescelia.tiendaonline.entity.Role;
import com.iescelia.tiendaonline.enums.OrderStatus;
import com.iescelia.tiendaonline.enums.RoleName;
import com.iescelia.tiendaonline.exception.InsufficientStockException;
import com.iescelia.tiendaonline.exception.InvalidOperationException;
import com.iescelia.tiendaonline.exception.ResourceNotFoundException;
import com.iescelia.tiendaonline.mapper.OrderMapper;
import com.iescelia.tiendaonline.repository.AppUserRepository;
import com.iescelia.tiendaonline.repository.OrderRepository;
import com.iescelia.tiendaonline.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private AppUserRepository userRepository;

    private OrderService orderService;
    private AppUser ana;
    private Product chair;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                orderRepository, productRepository, userRepository, new OrderMapper());
        ana = user(1L, "ana", RoleName.CLIENTE);
        chair = product(5L, "Silla", "49.90", 10);
    }

    @Test
    @DisplayName("Crear: descuenta el stock y guarda el precio actual")
    void createReducesStockAndCopiesPrice() {
        givenUser(ana);
        givenProducts(chair);
        givenOrderIsSaved();

        OrderResponse response = orderService.create(form(line(5L, 2)), "ana");

        assertThat(chair.getStock()).isEqualTo(8);
        assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).unitPrice()).isEqualByComparingTo("49.90");
        assertThat(response.total()).isEqualByComparingTo("99.80");
    }

    @Test
    @DisplayName("Crear: permite comprar justo todo el stock")
    void createAllowsBuyingAllStock() {
        givenUser(ana);
        givenProducts(chair);
        givenOrderIsSaved();

        orderService.create(form(line(5L, 10)), "ana");

        assertThat(chair.getStock()).isZero();
    }

    @Test
    @DisplayName("Crear: sin stock suficiente falla y no guarda el pedido")
    void createFailsWithoutStock() {
        givenUser(ana);
        givenProducts(chair);

        assertThatThrownBy(() -> orderService.create(form(line(5L, 11)), "ana"))
                .isInstanceOf(InsufficientStockException.class);

        assertThat(chair.getStock()).isEqualTo(10);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Crear: une las líneas repetidas del mismo producto")
    void createMergesRepeatedLines() {
        givenUser(ana);
        givenProducts(chair);
        givenOrderIsSaved();

        OrderResponse response = orderService.create(form(line(5L, 1), line(5L, 2)), "ana");

        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).quantity()).isEqualTo(3);
        assertThat(chair.getStock()).isEqualTo(7);
    }

    @Test
    @DisplayName("Cancelar: un pedido pendiente devuelve el stock")
    void cancelRestoresStock() {
        givenUser(ana);
        givenOrder(order(ana, OrderStatus.PENDING, chair, 2));

        OrderResponse response = orderService.cancel(100L, "ana");

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(chair.getStock()).isEqualTo(12);
    }

    @Test
    @DisplayName("Cancelar: un pedido confirmado no se puede cancelar")
    void cancelFailsWhenConfirmed() {
        givenUser(ana);
        givenOrder(order(ana, OrderStatus.CONFIRMED, chair, 2));

        assertThatThrownBy(() -> orderService.cancel(100L, "ana"))
                .isInstanceOf(InvalidOperationException.class);

        assertThat(chair.getStock()).isEqualTo(10);
    }

    @Test
    @DisplayName("Cancelar: un cliente no puede cancelar el pedido de otro")
    void cancelFailsForAnotherCustomer() {
        givenUser(user(2L, "luis", RoleName.CLIENTE));
        givenOrder(order(ana, OrderStatus.PENDING, chair, 2));

        assertThatThrownBy(() -> orderService.cancel(100L, "luis"))
                .isInstanceOf(ResourceNotFoundException.class);

        assertThat(chair.getStock()).isEqualTo(10);
    }

    @Test
    @DisplayName("Cancelar: un gestor puede cancelar el pedido de un cliente")
    void cancelAllowedForManager() {
        givenUser(user(3L, "marta", RoleName.GESTOR));
        givenOrder(order(ana, OrderStatus.PENDING, chair, 2));

        OrderResponse response = orderService.cancel(100L, "marta");

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    // --- Comportamiento de los mocks ---

    private void givenUser(AppUser user) {
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
    }

    private void givenProducts(Product... products) {
        when(productRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(products));
    }

    private void givenOrder(Order order) {
        when(orderRepository.findByIdForUpdate(order.getId())).thenReturn(Optional.of(order));
    }

    private void givenOrderIsSaved() {
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    // --- Datos de prueba ---

    private AppUser user(Long id, String username, RoleName roleName) {
        Role role = new Role();
        role.setName(roleName);
        AppUser user = new AppUser();
        user.setId(id);
        user.setUsername(username);
        user.getRoles().add(role);
        return user;
    }

    private Product product(Long id, String name, String price, int stock) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        return product;
    }

    private Order order(AppUser owner, OrderStatus status, Product product, int quantity) {
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());

        Order order = new Order();
        order.setId(100L);
        order.setUser(owner);
        order.setStatus(status);
        order.addItem(item);
        return order;
    }

    private OrderItemForm line(Long productId, int quantity) {
        OrderItemForm line = new OrderItemForm();
        line.setProductId(productId);
        line.setQuantity(quantity);
        return line;
    }

    private OrderForm form(OrderItemForm... lines) {
        OrderForm form = new OrderForm();
        form.setItems(List.of(lines));
        return form;
    }
}