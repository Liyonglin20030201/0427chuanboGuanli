package com.ship.management.repository;

import com.ship.management.entity.SparePartCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SparePartCategoryRepository extends JpaRepository<SparePartCategory, Long>, JpaSpecificationExecutor<SparePartCategory> {

    Optional<SparePartCategory> findByCategoryCode(String categoryCode);

    List<SparePartCategory> findByParentIsNullOrderBySortOrderAsc();

    List<SparePartCategory> findByParentIdOrderBySortOrderAsc(Long parentId);

    List<SparePartCategory> findByStatusOrderBySortOrderAsc(String status);

    Boolean existsByCategoryCode(String categoryCode);
}