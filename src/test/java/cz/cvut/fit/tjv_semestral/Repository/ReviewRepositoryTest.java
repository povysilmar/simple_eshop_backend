package cz.cvut.fit.tjv_semestral.Repository;

import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.domain.Review;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import cz.cvut.fit.tjv_semestral.repository.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)

public class ReviewRepositoryTest {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void testSaveReview(){
        Product product1 = new Product();
        product1.setName("product1");
        productRepository.save(product1);

        Review review1 = new Review();
        review1.setProduct(product1);
        review1.setScore(10);
        review1.setName("Anonym");
        reviewRepository.save(review1);

        Review savedReview = reviewRepository.save(review1);

        assertNotNull(savedReview.getId());
        assertEquals("Anonym", savedReview.getName());
        assertEquals(10, savedReview.getScore());
        assertEquals(product1.getId(), savedReview.getProduct().getId());
    }


    @Test
    void testFindReviewsByProduct() {
        Product product = new Product();
        product.setName("Test Product");
        product = productRepository.save(product);

        Review review1 = new Review();
        review1.setName("Alice");
        review1.setText("Good quality");
        review1.setScore(8);
        review1.setProduct(product);
        reviewRepository.save(review1);

        Review review2 = new Review();
        review2.setName("Bob");
        review2.setText("Loved it!");
        review2.setScore(10);
        review2.setProduct(product);
        reviewRepository.save(review2);

        List<Review> reviews = reviewRepository.findAllByProductEquals(product);

        assertEquals(2, reviews.size());
        assertTrue(reviews.stream().anyMatch(r -> r.getName().equals("Alice")));
        assertTrue(reviews.stream().anyMatch(r -> r.getName().equals("Bob")));
    }
}
