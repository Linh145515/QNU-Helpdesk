package com.qnu.helpdesk.repository;

import com.qnu.helpdesk.entity.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    List<Maintenance> findByDevice_Id(Long deviceId);

    List<Maintenance> findByStatus(String status);

    List<Maintenance> findByMaintenanceDateBetween(
            LocalDate startDate, LocalDate endDate);

    List<Maintenance> findByTechnician_Id(Long technicianId);
    
    
}
