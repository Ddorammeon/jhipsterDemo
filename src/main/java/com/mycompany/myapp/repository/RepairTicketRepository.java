package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.RepairTicket;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RepairTicketRepository extends JpaRepository<RepairTicket, Long>, JpaSpecificationExecutor<RepairTicket> {
    Optional<RepairTicket> findByTicketCode(String ticketCode);

    @Query(
        value = "select repairTicket from RepairTicket repairTicket " +
        "left join fetch repairTicket.asset " +
        "left join fetch repairTicket.usingDepartment " +
        "left join fetch repairTicket.managingDepartment " +
        "left join fetch repairTicket.reportedBy " +
        "left join fetch repairTicket.handledBy",
        countQuery = "select count(repairTicket) from RepairTicket repairTicket"
    )
    Page<RepairTicket> findAllWithEagerRelationships(Pageable pageable);

    @Query(
        "select repairTicket from RepairTicket repairTicket " +
        "left join fetch repairTicket.asset " +
        "left join fetch repairTicket.usingDepartment " +
        "left join fetch repairTicket.managingDepartment " +
        "left join fetch repairTicket.reportedBy " +
        "left join fetch repairTicket.handledBy " +
        "where repairTicket.id = :id"
    )
    Optional<RepairTicket> findOneWithEagerRelationships(@Param("id") Long id);
}
