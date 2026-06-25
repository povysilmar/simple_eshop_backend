package cz.cvut.fit.tjv_semestral.controller;

import cz.cvut.fit.tjv_semestral.controller.dto.ReviewDTO;
import cz.cvut.fit.tjv_semestral.controller.dto.mapper.Mapper;
import cz.cvut.fit.tjv_semestral.domain.Review;
import cz.cvut.fit.tjv_semestral.services.ReviewServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@Tag(name = "Reviews", description = "API pro správu recenzí")
public class ReviewController {

    private final ReviewServiceInterface reviewService;

    @Autowired
    public ReviewController(ReviewServiceInterface reviewService) {
        this.reviewService = reviewService;
    }

    @Operation(summary = "Add a review for a product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Review added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid review data"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<Void> addReview(@RequestBody ReviewDTO reviewDTO) {
        if(!validateDTO(reviewDTO)){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        try {
            reviewService.save(reviewDTO);
            return new ResponseEntity<>(HttpStatus.CREATED);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Get all reviews for a product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of reviews fetched successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{productID}")
    public ResponseEntity<List<ReviewDTO>> getAllReviews(@PathVariable Long productID) {
        if(productID == null){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        List<Review> reviewList = reviewService.findByProductID(productID);
        return new ResponseEntity<>(reviewList.stream().map(Mapper::reviewDOtoDTO).toList(), HttpStatus.OK);
    }

    @Operation(summary = "Get the average score of reviews for a product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Average score calculated successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/score/{productID}")
    public ResponseEntity<Integer> getReviewsScore(@PathVariable Long productID) {
        if(productID == null){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        List<Review> reviewList = reviewService.findByProductID(productID);
        if(reviewList.isEmpty()){
            return new ResponseEntity<>(-1, HttpStatus.OK);
        }
        int i = 0;
        int score = 0;
        for(Review review : reviewList){
            score += review.getScore();
            i++;
        }
        return new ResponseEntity<>(score/i, HttpStatus.OK);
    }

    private boolean validateDTO(ReviewDTO reviewDTO) {
        if(reviewDTO.name == null || reviewDTO.name.isEmpty()){
            reviewDTO.name = "Anonym";
        }
        return !(reviewDTO.productID == null || reviewDTO.score < 0 || reviewDTO.score > 10);
    }
}
