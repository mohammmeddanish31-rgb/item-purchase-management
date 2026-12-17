package com.example.inventory.repository;
import com.example.inventory.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface ItemTypeRepository extends JpaRepository<ItemType,Long> {
}
