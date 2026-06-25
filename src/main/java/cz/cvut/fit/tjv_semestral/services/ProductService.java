package cz.cvut.fit.tjv_semestral.services;

import cz.cvut.fit.tjv_semestral.domain.Order;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.domain.Review;
import cz.cvut.fit.tjv_semestral.repository.OrderRepository;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import cz.cvut.fit.tjv_semestral.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class ProductService implements ProductServiceInterface {
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;

    public ProductService(ProductRepository productRepository, ReviewRepository reviewRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public Product save(Product product) {
        return productRepository.save(product);
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public Product findById(Long id) {
        Optional<Product> product = productRepository.findById(id);
        if(product.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }
        return product.get();
    }

    @Override
    public void delete(Long id) {
        if(!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Review not Found");
        }
        Product product = findById(id);
        List<Review> reviews = reviewRepository.findAllByProductEquals(product);
        List<Order> orders = orderRepository.findAllByProductsContains(product);

        for(Order order : orders) {
            order.getProducts().remove(product);
            order.setSum(order.getSum() - product.getBasePrice());
        }
        reviewRepository.deleteAll(reviews);
        productRepository.deleteById(id);
    }

    public int getProductScore(Long productID) {
        Optional<Product> product = productRepository.findById(productID);
        if(product.isEmpty() || product.get().getReviews().isEmpty() ) {
            throw new IllegalArgumentException("Not Found");
        }
        List<Review> reviews = product.get().getReviews();

        int total = 0;
        for(Review review : reviews) {
            total += review.getScore();
        }
        return total/reviews.size();
    }
}
