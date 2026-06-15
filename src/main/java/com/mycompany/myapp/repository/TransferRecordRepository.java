package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.TransferRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TransferRecord entity.
 */
@Repository
public interface TransferRecordRepository extends JpaRepository<TransferRecord, Long>, JpaSpecificationExecutor<TransferRecord> {
    default Optional<TransferRecord> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<TransferRecord> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<TransferRecord> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select transferRecord from TransferRecord transferRecord left join fetch transferRecord.asset left join fetch transferRecord.fromDepartment left join fetch transferRecord.toDepartment left join fetch transferRecord.handledBy",
        countQuery = "select count(transferRecord) from TransferRecord transferRecord"
    )
    Page<TransferRecord> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select transferRecord from TransferRecord transferRecord left join fetch transferRecord.asset left join fetch transferRecord.fromDepartment left join fetch transferRecord.toDepartment left join fetch transferRecord.handledBy"
    )
    List<TransferRecord> findAllWithToOneRelationships();

    @Query(
        "select transferRecord from TransferRecord transferRecord left join fetch transferRecord.asset left join fetch transferRecord.fromDepartment left join fetch transferRecord.toDepartment left join fetch transferRecord.handledBy where transferRecord.id =:id"
    )
    Optional<TransferRecord> findOneWithToOneRelationships(@Param("id") Long id);
}
