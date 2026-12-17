package com.example.inventory.repository;
import com.example.inventory.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface ItemRepository extends JpaRepository<Item,Long> {
    // JPQL query executed by Hibernate.
    @Query("select i from Item i join fetch i.itemType order by i.id") List<Item> joined();
    // Serialize concurrent writes to this record.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    // JPQL query executed by Hibernate.
    @Query("select i from Item i where i.id=:id") Optional<Item> locked(@Param("id") Long id);
    boolean existsByItemTypeId(Long id);
}
