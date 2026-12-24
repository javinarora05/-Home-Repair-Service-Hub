package edu.sst.homerepairservicehub.repository;

import edu.sst.homerepairservicehub.entity.RepairRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {

    @Query("select distinct r from RepairRequest r join r.tags t where lower(t) = lower(:tag)")
    List<RepairRequest> findDistinctByTag(@Param("tag") String tag);

    // Spring Data reads this as: owner -> id
    List<RepairRequest> findByOwner_Id(Long ownerId);
}
