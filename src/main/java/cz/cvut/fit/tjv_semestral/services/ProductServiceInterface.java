package cz.cvut.fit.tjv_semestral.services;

import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;

import java.util.List;

public interface ProductServiceInterface {

    Product save(Product product);

    List<Product> findAll();

    Product findById(Long id);

    void delete(Long id);

    int getProductScore(Long productID);
}
