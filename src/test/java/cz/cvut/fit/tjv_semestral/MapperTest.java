package cz.cvut.fit.tjv_semestral;
import static org.junit.jupiter.api.Assertions.*;

import cz.cvut.fit.tjv_semestral.controller.dto.mapper.Mapper;
import org.junit.jupiter.api.Test;
import cz.cvut.fit.tjv_semestral.controller.dto.*;
import cz.cvut.fit.tjv_semestral.domain.*;

public class MapperTest {

    @Test
    public void testReviewDOtoDTO() {
        Review review = new Review();
        review.setId(1L);
        review.setName("John");
        review.setScore(9);
        review.setText("Great product!");
        Product product = new Product();
        product.setId(101L);
        review.setProduct(product);

        ReviewDTO dto = Mapper.reviewDOtoDTO(review);

        assertEquals(1L, dto.id);
        assertEquals("John", dto.name);
        assertEquals(9, dto.score);
        assertEquals("Great product!", dto.text);
        assertEquals(101L, dto.productID);
    }

    @Test
    public void testProductDOtoDTO() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Product 1");
        product.setBasePrice(200);

        ProductDTO dto = Mapper.productDOtoDTO(product);

        assertEquals(1L, dto.id);
        assertEquals("Product 1", dto.name);
        assertEquals(200, dto.basePrice);
    }

    @Test
    public void testProductDTOtoDO() {
        ProductDTO dto = new ProductDTO();
        dto.id = 1L;
        dto.name = "Product 1";
        dto.basePrice = 200;

        Product product = Mapper.productDTOtoDO(dto);

        assertEquals(1L, product.getId());
        assertEquals("Product 1", product.getName());
        assertEquals(200.0, product.getBasePrice());
    }

    @Test
    public void testOrderDOtoDTO() {
        Order order = new Order();
        order.setId(1L);
        order.setSum(1000);
        order.setStatus("OPEN");

        Product product = new Product();
        product.setId(101L);
        product.setName("Product 1");
        product.setBasePrice(200);

        order.addProduct(product);

        OrderDTO dto = Mapper.orderDOtoDTO(order);

        assertEquals(1L, dto.id);
        assertEquals(1000, dto.sum);
        assertEquals("OPEN", dto.status);
        assertEquals(1, dto.products.size());
        assertEquals(101L, dto.products.get(0).id);
    }

    @Test
    public void testOrderDOtoDTOemptyProduct() {
        Order order = new Order();
        order.setId(1L);
        order.setSum(1000);
        order.setStatus("OPEN");

        Product product = new Product();
        product.setId(101L);
        product.setName("Product 1");
        product.setBasePrice(200);


        OrderDTO dto = Mapper.orderDOtoDTO(order);

        assertEquals(1L, dto.id);
        assertEquals(1000, dto.sum);
        assertEquals("OPEN", dto.status);
        assertEquals(0, dto.products.size());
    }
}
