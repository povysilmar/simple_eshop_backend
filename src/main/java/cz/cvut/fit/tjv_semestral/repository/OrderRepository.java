package cz.cvut.fit.tjv_semestral.repository;

import cz.cvut.fit.tjv_semestral.domain.Order;
import cz.cvut.fit.tjv_semestral.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByDateBefore(LocalDate date);
    List<Order> findAllByProductsContains(Product product);
}

