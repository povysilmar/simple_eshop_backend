package cz.cvut.fit.tjv_semestral.services;

import cz.cvut.fit.tjv_semestral.controller.dto.ReviewDTO;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.domain.Review;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import cz.cvut.fit.tjv_semestral.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService implements ReviewServiceInterface {

    @Autowired
    public ReviewRepository reviewRepository;
    @Autowired
    public ProductRepository productRepository;


    @Override
    public Review save(ReviewDTO reviewDTO) {
        Optional<Product> product = productRepository.findById(reviewDTO.productID);
        if(product.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }

        Review review = new Review();

        review.setProduct(product.get());

        if (reviewDTO.name == null) {
            review.setName("Anonym");
        } else review.setName(reviewDTO.name);

        review.setScore(reviewDTO.score);

        if (reviewDTO.text == null) {
            review.setText("");
        } else review.setText(reviewDTO.text);


        product.get().getReviews().add(review);
        productRepository.save(product.get());
        return reviewRepository.save(review);
    }

    @Override
    public List<Review> findByProductID(Long productID) {

        Optional<Product> product = productRepository.findById(productID);
        if(product.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }

        return reviewRepository.findAllByProductEquals(product.get());

    }

}
