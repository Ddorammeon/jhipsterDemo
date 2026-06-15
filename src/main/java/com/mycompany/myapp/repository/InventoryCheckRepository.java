package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.InventoryCheck;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the InventoryCheck entity.
 */
@Repository
public interface InventoryCheckRepository extends JpaRepository<InventoryCheck, Long>, JpaSpecificationExecutor<InventoryCheck> {
    default Optional<InventoryCheck> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<InventoryCheck> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<InventoryCheck> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select inventoryCheck from InventoryCheck inventoryCheck left join fetch inventoryCheck.asset left join fetch inventoryCheck.department left join fetch inventoryCheck.checkedBy",
        countQuery = "select count(inventoryCheck) from InventoryCheck inventoryCheck"
    )
    Page<InventoryCheck> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select inventoryCheck from InventoryCheck inventoryCheck left join fetch inventoryCheck.asset left join fetch inventoryCheck.department left join fetch inventoryCheck.checkedBy"
    )
    List<InventoryCheck> findAllWithToOneRelationships();

    @Query(
        "select inventoryCheck from InventoryCheck inventoryCheck left join fetch inventoryCheck.asset left join fetch inventoryCheck.department left join fetch inventoryCheck.checkedBy where inventoryCheck.id =:id"
    )
    Optional<InventoryCheck> findOneWithToOneRelationships(@Param("id") Long id);
}
