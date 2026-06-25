package cz.cvut.fit.tjv_semestral.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @OneToMany(mappedBy = "product")
    private List<Review> reviews;

    @Column(name = "base_price")
    private int basePrice;

    public Product( String name, int base_price) {
        this.name = name;
        this.basePrice = base_price;
        reviews = new ArrayList<>();
    }
    public Product() {
        reviews = new ArrayList<>();
    }
}
