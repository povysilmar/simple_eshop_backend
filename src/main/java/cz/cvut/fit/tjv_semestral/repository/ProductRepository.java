package cz.cvut.fit.tjv_semestral.repository;

import cz.cvut.fit.tjv_semestral.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
