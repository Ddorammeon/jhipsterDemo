package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.Asset;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Asset entity.
 */
@Repository
public interface AssetRepository extends JpaRepository<Asset, Long>, JpaSpecificationExecutor<Asset> {
    Optional<Asset> findByCode(String code);

    default Optional<Asset> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Asset> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Asset> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select asset from Asset asset left join fetch asset.category left join fetch asset.department left join fetch asset.managingDepartment left join fetch asset.location left join fetch asset.supplier left join fetch asset.manufacturer left join fetch asset.countryOfOrigin",
        countQuery = "select count(asset) from Asset asset"
    )
    Page<Asset> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select asset from Asset asset left join fetch asset.category left join fetch asset.department left join fetch asset.managingDepartment left join fetch asset.location left join fetch asset.supplier left join fetch asset.manufacturer left join fetch asset.countryOfOrigin"
    )
    List<Asset> findAllWithToOneRelationships();

    @Query(
        "select asset from Asset asset left join fetch asset.category left join fetch asset.department left join fetch asset.managingDepartment left join fetch asset.location left join fetch asset.supplier left join fetch asset.manufacturer left join fetch asset.countryOfOrigin where asset.id =:id"
    )
    Optional<Asset> findOneWithToOneRelationships(@Param("id") Long id);
}
