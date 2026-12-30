package com.iescelia.tiendaonline.service;

import com.iescelia.tiendaonline.TestcontainersConfiguration;
import com.iescelia.tiendaonline.dto.OrderForm;
import com.iescelia.tiendaonline.dto.OrderItemForm;
import com.iescelia.tiendaonline.dto.OrderResponse;
import com.iescelia.tiendaonline.dto.RegisterForm;
import com.iescelia.tiendaonline.entity.Brand;
import com.iescelia.tiendaonline.entity.Category;
import com.iescelia.tiendaonline.entity.Product;
import com.iescelia.tiendaonline.enums.OrderStatus;
import com.iescelia.tiendaonline.exception.InsufficientStockException;
import com.iescelia.tiendaonline.repository.AppUserRepository;
import com.iescelia.tiendaonline.repository.BrandRepository;
import com.iescelia.tiendaonline.repository.CategoryRepository;
import com.iescelia.tiendaonline.repository.OrderRepository;
import com.iescelia.tiendaonline.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;
    @Autowired
    private UserService userService;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private BrandRepository brandRepository;
    @Autowired
    private AppUserRepository userRepository;

    private Category category;
    private Brand brand;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        brandRepository.deleteAll();
        userRepository.deleteAll();

        category = new Category();
        category.setName("Muebles");
        category = categoryRepository.save(category);

        brand = new Brand();
        brand.setName("Marca de prueba");
        brand.setCountry("España");
        brand = brandRepository.save(brand);

        RegisterForm form = new RegisterForm();
        form.setUsername("ana");
        form.setEmail("ana@example.com");
        form.setPassword("clave-de-prueba");
        userService.register(form);
    }

    @Test
    @DisplayName("Si falla un producto, no se guarda nada")
    void nothingIsSavedWhenOneProductFails() {
        Product chair = saveProduct("Silla", 10);
        Product table = saveProduct("Mesa", 1);

        assertThatThrownBy(() -> orderService.create(
                form(line(chair, 2), line(table, 5)), "ana"))
                .isInstanceOf(InsufficientStockException.class);

        assertThat(stockOf(chair)).isEqualTo(10);
        assertThat(stockOf(table)).isEqualTo(1);
        assertThat(orderRepository.count()).isZero();
    }

    @Test
    @DisplayName("Dos compras a la vez de la última unidad: solo una lo consigue")
    void onlyOneBuyerGetsTheLastUnit() throws Exception {
        Product chair = saveProduct("Silla", 1);
        CyclicBarrier barrier = new CyclicBarrier(2);
        Callable<Boolean> buy = () -> {
            barrier.await();
            try {
                orderService.create(form(line(chair, 1)), "ana");
                return true;
            } catch (InsufficientStockException e) {
                return false;
            }
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = executor.submit(buy);
            Future<Boolean> second = executor.submit(buy);
            assertThat(List.of(first.get(), second.get()))
                    .containsExactlyInAnyOrder(true, false);
        } finally {
            executor.shutdown();
        }

        assertThat(stockOf(chair)).isZero();
        assertThat(orderRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Crear y cancelar deja el stock como estaba")
    void cancelRestoresStockInDatabase() {
        Product chair = saveProduct("Silla", 10);
        OrderResponse order = orderService.create(form(line(chair, 3)), "ana");
        assertThat(stockOf(chair)).isEqualTo(7);

        orderService.cancel(order.id(), "ana");

        assertThat(stockOf(chair)).isEqualTo(10);
        assertThat(orderService.findById(order.id(), "ana").status())
                .isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    @DisplayName("Un cliente no puede confirmar pedidos")
    void customerCannotConfirm() {
        OrderResponse order = orderService.create(
                form(line(saveProduct("Silla", 10), 1)), "ana");

        assertThatThrownBy(() -> orderService.confirm(order.id()))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("Un gestor puede confirmar pedidos")
    void managerCanConfirm() {
        OrderResponse order = orderService.create(
                form(line(saveProduct("Silla", 10), 1)), "ana");

        assertThat(orderService.confirm(order.id()).status())
                .isEqualTo(OrderStatus.CONFIRMED);
    }

    private Product saveProduct(String name, int stock) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(new BigDecimal("49.90"));
        product.setStock(stock);
        product.setCategory(category);
        product.setBrand(brand);
        return productRepository.save(product);
    }

    private int stockOf(Product product) {
        return productRepository.findById(product.getId()).orElseThrow().getStock();
    }

    private OrderItemForm line(Product product, int quantity) {
        OrderItemForm line = new OrderItemForm();
        line.setProductId(product.getId());
        line.setQuantity(quantity);
        return line;
    }

    private OrderForm form(OrderItemForm... lines) {
        OrderForm form = new OrderForm();
        form.setItems(List.of(lines));
        return form;
    }
}
