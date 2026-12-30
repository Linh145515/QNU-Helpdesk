package com.qnu.helpdesk.repository;

import com.qnu.helpdesk.entity.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {

    Optional<Request> findByRequestCode(String requestCode);

    List<Request> findByUser_Id(Long userId);

    List<Request> findByTechnician_Id(Long technicianId);

    List<Request> findByDevice_Id(Long deviceId);

    List<Request> findByStatus(String status);

    long countByStatus(String status);
}
