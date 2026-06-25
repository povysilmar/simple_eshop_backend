package cz.cvut.fit.tjv_semestral.Controller;

import cz.cvut.fit.tjv_semestral.controller.ProductController;
import cz.cvut.fit.tjv_semestral.controller.dto.ProductDTO;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.services.ProductServiceInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductServiceInterface productService;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setup() {
        // Reset mock behavior before each test
        reset(productService);
    }

    @Test
    void getAllProducts_ShouldReturn200_WhenProductsExist() throws Exception {
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("Product 1");
        product1.setBasePrice(100);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Product 2");
        product2.setBasePrice(200);

        when(productService.findAll()).thenReturn(List.of(product1, product2));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void addItem_ShouldReturn201_WhenProductIsValid() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Product 1\",\"basePrice\":100}"))
                .andExpect(status().isCreated());
    }

    @Test
    void addItem_ShouldReturn400_WhenProductIsInvalid() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":null,\"basePrice\":-10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteItem_ShouldReturn200_WhenProductExists() throws Exception {
        doNothing().when(productService).delete(1L);

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteItem_ShouldReturn404_WhenProductDoesNotExist() throws Exception {
        doThrow(new RuntimeException("Product not found")).when(productService).delete(99L);

        mockMvc.perform(delete("/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProductScore_ShouldReturn200_WhenProductExists() throws Exception {
        when(productService.getProductScore(1L)).thenReturn(85);

        mockMvc.perform(get("/products/score/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("85"));
    }

    @Test
    void getProductScore_ShouldReturn404_WhenProductNotFound() throws Exception {
        when(productService.getProductScore(99L)).thenThrow(new RuntimeException("Product not found"));

        mockMvc.perform(get("/products/score/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProductById_ShouldReturn200_WhenProductExists() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Product 1");
        product.setBasePrice(100);

        when(productService.findById(1L)).thenReturn(product);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Product 1"))
                .andExpect(jsonPath("$.basePrice").value(100));
    }

    @Test
    void getProductById_ShouldReturn404_WhenProductNotFound() throws Exception {
        when(productService.findById(99L)).thenThrow(new RuntimeException("Product not found"));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound());
    }
}
