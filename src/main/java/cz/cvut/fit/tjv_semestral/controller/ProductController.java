package cz.cvut.fit.tjv_semestral.controller;

import cz.cvut.fit.tjv_semestral.controller.dto.ProductDTO;
import cz.cvut.fit.tjv_semestral.controller.dto.mapper.Mapper;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.services.OrderService;
import cz.cvut.fit.tjv_semestral.services.OrderServiceInterface;
import cz.cvut.fit.tjv_semestral.services.ProductServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@Tag(name = "Products", description = "API pro správu produktů")
public class ProductController {
    @Autowired
    ProductServiceInterface productService;
    @Autowired
    private OrderServiceInterface orderService;

    @Operation(summary = "Get all products")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of products fetched successfully")
    })
    @GetMapping
    ResponseEntity<List<ProductDTO>> getAllProducts(){
        List<Product> products = productService.findAll();
        return new ResponseEntity<>(products.stream().map(Mapper::productDOtoDTO).toList(), HttpStatus.OK);
    }

    @Operation(summary = "Add a new product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid product data")
    })
    @PostMapping
    ResponseEntity<Void> addItem(@RequestBody ProductDTO productDTO){
        if(!validateDTO(productDTO)){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        productService.save(Mapper.productDTOtoDO(productDTO));
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @Operation(summary = "Delete a product by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteItem(@PathVariable Long id){
        try {
            productService.delete(id);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @Operation(summary = "Get the score of a product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product score fetched successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @GetMapping("/score/{id}")
    ResponseEntity<Integer> getProductScore(@PathVariable Long id){
        try {
            int score = productService.getProductScore(id);
            return new ResponseEntity<>(score, HttpStatus.OK);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @Operation(summary = "Get product details by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product details fetched successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @GetMapping("/{id}")
    ResponseEntity<ProductDTO> getProductById(@PathVariable Long id){
        try {
            return new ResponseEntity<>(Mapper.productDOtoDTO(productService.findById(id)), HttpStatus.OK);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    private boolean validateDTO(ProductDTO productDTO) {
        return !(productDTO.basePrice < 0 || productDTO.name == null);
    }
}
