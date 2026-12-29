package com.soumith.producthub.repository;

import com.soumith.producthub.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            select p
            from Product p
            where (:keyword is null
                or lower(p.title) like lower(concat('%', :keyword, '%'))
                or lower(p.description) like lower(concat('%', :keyword, '%')))
              and (:category is null
                or lower(p.category) = lower(:category))
            """)
    Page<Product> search(
            @Param("keyword") String keyword,
            @Param("category") String category,
            Pageable pageable
    );
}
