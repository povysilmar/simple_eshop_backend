package cz.cvut.fit.tjv_semestral.services;

import cz.cvut.fit.tjv_semestral.controller.dto.ReviewDTO;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.domain.Review;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import cz.cvut.fit.tjv_semestral.repository.ReviewRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewServiceInterface {

    public List<Review> findByProductID(Long productID);
    public Review save(ReviewDTO reviewDTO);
    //public int getProductScore(Long productID);

}
