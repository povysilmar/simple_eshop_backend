package cz.cvut.fit.tjv_semestral.Service;

import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.domain.Review;
import cz.cvut.fit.tjv_semestral.repository.OrderRepository;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import cz.cvut.fit.tjv_semestral.repository.ReviewRepository;
import cz.cvut.fit.tjv_semestral.services.ProductService;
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

class ProductServiceTests {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private OrderRepository orderRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);
        productService = new ProductService(productRepository, reviewRepository, orderRepository);

    }

    @Test
    void testFindById_ProductNotFound() {
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            productService.findById(productId);
        });

        assertEquals("Product not found", thrown.getMessage()); // Očekávaná zpráva
    }


    @Test
    void testFindById_Success() {
        Long productId = 1L;
        Product product = new Product();
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Product foundProduct = productService.findById(productId);

        assertNotNull(foundProduct);
    }

    @Test
    void testSave_ProductSaved() {
        Product product = new Product();
        when(productRepository.save(product)).thenReturn(product);

        Product savedProduct = productService.save(product);

        assertNotNull(savedProduct);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void testGetProductScore_Success() {
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);

        Review review1 = new Review();
        review1.setScore(10);
        Review review2 = new Review();
        review2.setScore(2);

        List<Review> reviews = new ArrayList<>(Arrays.asList(review1, review2));

        product.setReviews(reviews);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        int score = productService.getProductScore(productId);

        assertEquals(6, score);
    }

    @Test
    void testGetProductScore_ProductNotFound() {
        Long productId = 1L;

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            productService.getProductScore(productId);
        });
        assertEquals("Not Found", thrown.getMessage());
    }

    @Test
    void testGetProductScore_NoScore() {
        Long productId = 1L;
        Product product = new Product();

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            productService.getProductScore(productId);
        });

        assertEquals("Not Found", thrown.getMessage());
    }

}
