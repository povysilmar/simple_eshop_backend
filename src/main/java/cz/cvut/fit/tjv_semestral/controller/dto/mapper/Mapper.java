package cz.cvut.fit.tjv_semestral.controller.dto.mapper;

import cz.cvut.fit.tjv_semestral.controller.dto.OrderDTO;
import cz.cvut.fit.tjv_semestral.controller.dto.ProductDTO;
import cz.cvut.fit.tjv_semestral.controller.dto.ReviewDTO;
import cz.cvut.fit.tjv_semestral.domain.Order;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.domain.Review;

import java.util.List;
import java.util.stream.Collectors;

public class Mapper {
    /*public Review reviewToDO(ReviewDTO dto) {
        Review review = new Review();

        if (dto.name == null) {
            review.setName("Anonym");
        } else review.setName(dto.name);

        review.setScore(dto.score);

        if (dto.text == null) {
            review.setText("");
        } else review.setName(dto.text);


        return review;
    }
    */
    public static final ReviewDTO reviewDOtoDTO(Review review){
        ReviewDTO reviewDTO = new ReviewDTO();
        reviewDTO.score = review.getScore();
        reviewDTO.id = review.getId();
        reviewDTO.name = review.getName();
        reviewDTO.text = review.getText();
        reviewDTO.productID = review.getProduct().getId();
        return reviewDTO;
    }

    public static final ProductDTO productDOtoDTO(Product product){
        ProductDTO productDTO = new ProductDTO();
        productDTO.id = product.getId();
        productDTO.name = product.getName();
        productDTO.basePrice = product.getBasePrice();
        return productDTO;
    }

    public static final Product productDTOtoDO(ProductDTO productDTO){
        Product product = new Product();
        product.setBasePrice(productDTO.basePrice);
        product.setId(productDTO.id);
        product.setName(productDTO.name);
        return product;
    }

    public static final OrderDTO orderDOtoDTO(Order order) {
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.sum = order.getSum();
        List<Product> products = order.getProducts();
        orderDTO.products = products.stream()
                    .map(Mapper::productDOtoDTO)
                    .collect(Collectors.toList());


        orderDTO.status = order.getStatus();
        orderDTO.id = order.getId();
        return orderDTO;
    }

}
