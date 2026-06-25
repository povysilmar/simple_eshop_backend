package cz.cvut.fit.tjv_semestral.Controller;

import cz.cvut.fit.tjv_semestral.controller.ReviewController;
import cz.cvut.fit.tjv_semestral.controller.dto.ReviewDTO;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.domain.Review;
import cz.cvut.fit.tjv_semestral.repository.ReviewRepository;
import cz.cvut.fit.tjv_semestral.services.ReviewServiceInterface;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
public class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReviewServiceInterface reviewService;

    private ReviewDTO reviewDTO;

    @Autowired
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewController reviewController;

    @BeforeEach
    void setup() {
        reviewRepository.deleteAll();

    }

    @Test
    void addReview_ShouldReturn201_WhenReviewIsValid() throws Exception {

        when(reviewService.save(any(ReviewDTO.class))).thenReturn(null);

        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test User\",\"productID\":1,\"score\":8}"))
                .andExpect(status().isCreated()); // Očekáváme, že status bude 201 CREATED
    }

    @Test
    void addReview_ShouldReturn400_WhenReviewIsInvalid() throws Exception {
        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test User\",\"productID\":1,\"score\":-1}"))
                .andExpect(status().isBadRequest()); // Očekáváme, že status bude 400 BAD_REQUEST
    }

    @Test
    void getAllReviews_ShouldReturn200_WhenReviewsExist() throws Exception {
        Product product = new Product();
        product.setId(1L);

        Review review1 = new Review();
        review1.setName("Test1");
        review1.setProduct(product);

        Review review2 = new Review();
        review2.setName("Test2");
        review2.setProduct(product);

        when(reviewService.findByProductID(1L)).thenReturn(List.of(review1, review2));

        mockMvc.perform(get("/reviews/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(reviewService).findByProductID(1L);
    }


    @Test
    void getReviewsScore_ShouldReturn200_WhenReviewsExist() throws Exception {
        Review review1 = new Review();
        Review review2 = new Review();
        review1.setScore(10);
        review2.setScore(6);
        reviewRepository.save(review1);
        reviewRepository.save(review2);
        when(reviewService.findByProductID(1L)).thenReturn(List.of(
                review1,
                review2
        ));

        mockMvc.perform(get("/reviews/score/" + 1L))
                .andExpect(status().isOk())
                .andExpect(content().string("8"));
    }

}
