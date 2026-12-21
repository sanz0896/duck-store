
package com.sanz.duck_app.repository;

import com.sanz.duck_app.constant.enums.DuckColor;
import com.sanz.duck_app.constant.enums.DuckSize;
import com.sanz.duck_app.entity.Duck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DuckRepository extends JpaRepository<Duck, Integer> {

    List<Duck> findByDeletedFalseOrderByQuantityAsc();
    Optional<Duck> findByColorAndSizeAndPrice(DuckColor color, DuckSize size, BigDecimal price);
    Optional<Duck> findByIdAndDeletedFalse(Integer id);

    @Modifying
    @Query(value = """
        INSERT INTO ducks (color, size, price, quantity, deleted)
        VALUES (:color, :size, :price, :quantity, FALSE) AS new
        ON DUPLICATE KEY UPDATE
            quantity = ducks.quantity + new.quantity,
            deleted = FALSE
        """, nativeQuery = true)
    int addOrMergeDuck(@Param("color") String color, @Param("size") String size, @Param("price") BigDecimal price,
            @Param("quantity") Integer quantity );


    Optional<Duck> findFirstByColorAndSizeAndDeletedFalseOrderByPriceAsc(DuckColor color, DuckSize size);


}
