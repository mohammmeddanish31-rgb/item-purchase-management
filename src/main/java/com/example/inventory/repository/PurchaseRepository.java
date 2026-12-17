package com.example.inventory.repository;
import com.example.inventory.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface PurchaseRepository extends JpaRepository<Purchase,Long> {
    // Serialize concurrent writes to this record.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    // JPQL query executed by Hibernate.
    @Query("select p from Purchase p where p.id=:id") Optional<Purchase> locked(@Param("id") Long id);
}
