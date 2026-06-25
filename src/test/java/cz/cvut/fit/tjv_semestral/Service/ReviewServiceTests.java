package cz.cvut.fit.tjv_semestral.Service;

import cz.cvut.fit.tjv_semestral.controller.dto.ReviewDTO;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.domain.Review;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import cz.cvut.fit.tjv_semestral.repository.ReviewRepository;
import cz.cvut.fit.tjv_semestral.services.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ProductRepository productRepository;

    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        reviewService = new ReviewService();
        reviewService.reviewRepository = reviewRepository;
        reviewService.productRepository = productRepository;
    }

    @Test
    void testSave_ProductNotFound() {
        ReviewDTO reviewDTO = new ReviewDTO();
        reviewDTO.productID = 1L;
        when(productRepository.findById(reviewDTO.productID)).thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            reviewService.save(reviewDTO);
        });
        assertEquals("Product not found", thrown.getMessage());
    }

    @Test
    void testSave_Success() {
        ReviewDTO reviewDTO = new ReviewDTO();
        reviewDTO.productID = 1L;
        Product product = new Product();
        System.out.println(product.getReviews() != null);

        when(productRepository.findById(reviewDTO.productID)).thenReturn(Optional.of(product));
        Review review = new Review();
        review.setProduct(product);
        review.setScore(10);

        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        Review savedReview = reviewService.save(reviewDTO);

        assertNotNull(savedReview);
        assertEquals(1, product.getReviews().size());
        verify(reviewRepository, times(1)).save(any(Review.class));
    }

    @Test
    void testFindByProductId_Success() {
        Long review1Id = 1L;
        Long review2Id = 2L;
        Review review1 = new Review();
        Review review2 = new Review();

        Long product1Id = 1L;
        Product product1 = new Product();

        List<Review> reviews = List.of(review1, review2);

        product1.setReviews(reviews);
        when(productRepository.findById(product1Id)).thenReturn(Optional.of(product1));
        when(reviewRepository.findAllByProductEquals(product1)).thenReturn(reviews);

        List<Review> result = reviewService.findByProductID(product1Id);
        verify(reviewRepository, times(1)).findAllByProductEquals(product1);
        assertEquals(result, reviews);

    }

    @Test
    void testFindByProductId_ProductNotFound() {
        Long product1Id = 1L;

        when(productRepository.findById(product1Id)).thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            reviewService.findByProductID(product1Id);
        });
        assertEquals("Product not found", thrown.getMessage());
    }
}
