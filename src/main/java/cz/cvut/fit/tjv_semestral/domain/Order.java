package cz.cvut.fit.tjv_semestral.domain;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Getter
@Setter

@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_order")
    private Long id;
    private LocalDate date;
    private int sum;
    private String status;
    private String email;
    @ManyToMany
    private List<Product> products = new ArrayList<>();

    public Order() {
        date = LocalDate.now();
        sum = 0;
        status = "created";
    }

    public void setSum(int sum) {
        if (sum < 0) {
            throw new IllegalArgumentException("Sum cannot be negative");
        }
        this.sum = sum;
    }

    public void addProduct(Product product) {
        products.add(product);
    }

}
