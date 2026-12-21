package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("select distinct product from Product product join product.tags tag where lower(tag) = lower(:tag)")
    List<Product> findDistinctByTag(@Param("tag") String tag);

    List<Product> findByOwner_Id(Long ownerId);
}