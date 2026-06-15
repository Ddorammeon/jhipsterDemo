package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.AssetServiceRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AssetServiceRecord entity.
 */
@Repository
public interface AssetServiceRecordRepository
    extends JpaRepository<AssetServiceRecord, Long>, JpaSpecificationExecutor<AssetServiceRecord> {
    default Optional<AssetServiceRecord> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<AssetServiceRecord> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<AssetServiceRecord> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select assetServiceRecord from AssetServiceRecord assetServiceRecord left join fetch assetServiceRecord.asset left join fetch assetServiceRecord.performedBy",
        countQuery = "select count(assetServiceRecord) from AssetServiceRecord assetServiceRecord"
    )
    Page<AssetServiceRecord> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select assetServiceRecord from AssetServiceRecord assetServiceRecord left join fetch assetServiceRecord.asset left join fetch assetServiceRecord.performedBy"
    )
    List<AssetServiceRecord> findAllWithToOneRelationships();

    @Query(
        "select assetServiceRecord from AssetServiceRecord assetServiceRecord left join fetch assetServiceRecord.asset left join fetch assetServiceRecord.performedBy where assetServiceRecord.id =:id"
    )
    Optional<AssetServiceRecord> findOneWithToOneRelationships(@Param("id") Long id);
}
