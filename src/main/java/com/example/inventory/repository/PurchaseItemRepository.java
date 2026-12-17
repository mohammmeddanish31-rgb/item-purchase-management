package com.example.inventory.repository;
import com.example.inventory.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface PurchaseItemRepository extends JpaRepository<PurchaseItem,Long> {
    // JPQL query executed by Hibernate.
    @Query("select l from PurchaseItem l join fetch l.purchase p join fetch l.item i join fetch i.itemType where p.id=:id order by l.id") List<PurchaseItem> details(@Param("id") Long id);
    boolean existsByItemId(Long id);
}
