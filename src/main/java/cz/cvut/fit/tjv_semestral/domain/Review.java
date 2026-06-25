package cz.cvut.fit.tjv_semestral.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "reviews")
@Getter
@Setter

public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_review")
    private Long id;
    private int score;
    private String text;
    private String name;

    @ManyToOne
    @JoinColumn(name="product_id")
    private Product product;




    public Review() {}

    public Review(int score, String text, String name) {
        this.score = score;
        this.text = text;
        this.name = name;
    }
    public void setScore(int score) {
        if(score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100");
        }
        this.score = score;
    }
}
