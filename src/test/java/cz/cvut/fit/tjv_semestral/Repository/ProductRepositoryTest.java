package cz.cvut.fit.tjv_semestral.Repository;

import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.repository.OrderRepository;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import cz.cvut.fit.tjv_semestral.repository.ReviewRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProductRepositoryTest {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ReviewRepository reviewRepository;

    @BeforeEach
    void setup(){
        reviewRepository.deleteAll();
        orderRepository.deleteAll();
        productRepository.deleteAll();
    }
    @Test
    void TestSaveAndFindById(){
        Product product = new Product();
        product.setName("test");
        product.setBasePrice(100);
        productRepository.save(product);
        Optional<Product> foundProduct = productRepository.findById(product.getId());
        assertTrue(foundProduct.isPresent());
        assertEquals(product, foundProduct.get());
    }


    @Test
    void TestDeleteById(){
        Product product = new Product();
        product.setName("test");
        product.setBasePrice(100);

        productRepository.save(product);
        productRepository.deleteById(product.getId());

        Optional<Product> foundProduct = productRepository.findById(product.getId());

        assertFalse(foundProduct.isPresent());
    }

    @Test
    //@Transactional
    void TestFindAll(){
        Product product1 = new Product();
        product1.setName("test1");
        product1.setBasePrice(100);

        Product product2 = new Product();
        product2.setName("test2");
        product2.setBasePrice(200);
        productRepository.save(product1);
        productRepository.save(product2);

        List<Product> products = productRepository.findAll();

        assertEquals(2, products.size());
        assertTrue(products.contains(product1));
        assertTrue(products.contains(product2));
    }
}
