package cz.cvut.fit.tjv_semestral.Repository;


import cz.cvut.fit.tjv_semestral.domain.Order;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.repository.OrderRepository;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class OrderRepositoryTest {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setup(){
        orderRepository.deleteAll();
        //productRepository.deleteAll();
    }

    @Test
    void TestAddOrderAndFindByID() {
        Order order = new Order();
        Product product = new Product();
        order.getProducts().add(product);
        orderRepository.save(order);
        Order nOrder = orderRepository.findById(order.getId()).get();

        assertEquals(order.getId(), nOrder.getId());
        assertEquals(order.getProducts().size(), nOrder.getProducts().size());
        assertEquals(product, nOrder.getProducts().get(0));
    }

    @Test
    void TestUpdateOrderAddItem(){

        Order order = new Order();
        Product product = new Product();

        productRepository.save(product);
        orderRepository.save(order);

        Order nOrder = orderRepository.findById(order.getId()).get();
        nOrder.getProducts().add(product);
        orderRepository.save(nOrder);

        Order UpdatedOrder = orderRepository.findById(order.getId()).get();
        assertEquals(product, UpdatedOrder.getProducts().get(0));

    }


    @Test
    void TestUpdateOrderRemoveItem(){

        Product product = new Product();
        productRepository.save(product);

        Order order = new Order();
        order.getProducts().add(product);
        orderRepository.save(order);

        Order nOrder = orderRepository.findById(order.getId()).get();
        nOrder.getProducts().remove(product);
        orderRepository.save(nOrder);

        Order UpdatedOrder = orderRepository.findById(order.getId()).get();
        assert(UpdatedOrder.getProducts().isEmpty());
        assertEquals(order.getId(), UpdatedOrder.getId());
    }

    @Test
    void TestGetAllBeforeDate(){
        Order order1 = new Order();
        order1.setDate(LocalDate.of(2025, 6, 7));
        Order order2 = new Order();
        order2.setDate(LocalDate.of(2024, 2, 12));
        Order order3 = new Order();
        order3.setDate(LocalDate.of(1822, 9, 20));
        Order order4 = new Order();
        order4.setDate(LocalDate.of(3044, 6, 7));
        Order order5 = new Order();
        order5.setDate(LocalDate.of(2024, 2, 13));

        orderRepository.save(order1);
        orderRepository.save(order2);
        orderRepository.save(order3);
        orderRepository.save(order4);

        List<Order> result = orderRepository.findByDateBefore(LocalDate.of(2024, 2, 13));
        assertEquals(2, result.size());
        assert(result.contains(order2));
        assert(result.contains(order3));

    }
}
