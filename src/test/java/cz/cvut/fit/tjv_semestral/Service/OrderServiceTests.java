package cz.cvut.fit.tjv_semestral.Service;

import cz.cvut.fit.tjv_semestral.domain.Order;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.repository.OrderRepository;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import cz.cvut.fit.tjv_semestral.services.OrderService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderService();
        orderService.orderRepository = orderRepository;
        orderService.productRepository = productRepository;
    }

    @Test
    void testGetTotal_OrderNotFound() {
        Long orderId = 1L;
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            orderService.getTotal(orderId);
        });

        assertEquals("Order not found", thrown.getMessage());
    }

    @Test
    void testGetTotal_Success() {
        Long orderId = 1L;
        Product product1 = new Product();
        product1.setBasePrice(100);
        Product product2 = new Product();
        product2.setBasePrice(200);

        Order order = new Order();
        order.setProducts(Arrays.asList(product1, product2));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        int total = orderService.getTotal(orderId);

        assertEquals(300, total);

    }

    @Test
    void testFinishOrder_OrderNotFound() {
        // Arrange
        Long orderId = 1L;
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            orderService.finishOrder(orderId);
        });
        assertEquals("Order not found", thrown.getMessage());
    }

    @Test
    void testFinishOrder_Success() {
        Long orderId = 1L;
        Order order = new Order();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        orderService.finishOrder(orderId);

        verify(orderRepository, times(1)).save(order);
        assertEquals("finished", order.getStatus());
    }

    @Test
    void testAddItem_OrderNotFound() {
        Long orderId = 1L;
        Order order = new Order();

        Product product1 = new Product();
        product1.setBasePrice(100);
        product1.setId(2L);

        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        when(productRepository.findById(product1.getId())).thenReturn(Optional.of(product1));



        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            orderService.addItem(orderId, product1.getId());
        });

        assertEquals("Order or product not found", thrown.getMessage());
    }

    @Test
    void testAddItem_ItemNotFound() {
        Long orderId = 1L;
        Order order = new Order();


        Long productId = 1L;

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findById(productId)).thenReturn(Optional.empty());



        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            orderService.addItem(orderId, productId);
        });

        assertEquals("Order or product not found", thrown.getMessage());
    }

    @Test
    void testAddItem_Success() {
        Long orderId = 1L;
        Order order = new Order();
        Long productId = 1L;
        Product product1 = new Product();
        product1.setId(1L);
        System.out.println("PRODUCT ID (ADD ITEM SUCCESS) : " + product1.getId());

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product1));

        orderService.addItem(orderId, product1.getId());
        verify(orderRepository, times(1)).save(order);

        assertEquals(product1, order.getProducts().get(0));
    }

    @Test
    void testAddItem_ItemAlreadyExists() {
        Long orderId = 1L;
        Order order = new Order();
        Long product1Id = 1L;
        Product product1 = new Product();
        product1.setId(1L);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findById(product1Id)).thenReturn(Optional.of(product1));

        orderService.addItem(orderId, product1Id);

        EntityExistsException thrown = assertThrows(EntityExistsException.class, () -> {
            orderService.addItem(orderId, product1Id);
        });

        assertEquals("Product already in Order", thrown.getMessage());
    }

    @Test
    void testDeleteItem_Success() {
        Long productId = 1L;
        Product product1 = new Product();
        product1.setId(1L);

        List<Product> products = new ArrayList<>(Arrays.asList(product1));

        Long orderId = 1L;
        Order order = new Order();
        order.setProducts(products);


        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product1));

        orderService.deleteItemFromOrder(orderId, productId);
        verify(orderRepository, times(1)).save(order);

        assert(order.getProducts().isEmpty());
    }

    @Test
    void testDeleteItem_OrderNotFound() {
        Long productId = 1L;
        Product product1 = new Product();
        product1.setId(1L);


        Long orderId = 1L;

        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        when(productRepository.findById(productId)).thenReturn(Optional.of(product1));

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            orderService.deleteItemFromOrder(orderId, productId);
        });

        assertEquals("Order or product not found", thrown.getMessage());
    }

    @Test
    void testDeleteItem_ProductNotFound() {
        Long productId = 1L;
        Long orderId = 1L;
        Order order = new Order();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            orderService.deleteItemFromOrder(orderId, productId);
        });

        assertEquals("Order or product not found", thrown.getMessage());
    }

    @Test
    void testDeleteItem_ProductNotInOrder() {
        Long productId = 1L;
        Product product1 = new Product();
        product1.setId(1L);

        Long orderId = 1L;
        Order order = new Order();


        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product1));

        EntityNotFoundException thrown = assertThrows(EntityNotFoundException.class, () -> {
            orderService.deleteItemFromOrder(orderId, productId);
        });

        assertEquals("Product not in Order", thrown.getMessage());
    }

    @Test
    void testGetOrderById_Success() {
        Long orderId = 1L;
        Order order = new Order();
        order.setId(orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        Order nOrder = orderService.getOrderByID(orderId);

        assertEquals(order, nOrder);
    }

    @Test
    void testGetOrderById_NotFound() {
        Long orderId = 1L;

        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            orderService.getOrderByID(orderId);
        });

        assertEquals("Order not found", thrown.getMessage());
    }

}


