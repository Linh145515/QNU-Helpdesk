package com.qnu.helpdesk.repository;

import com.qnu.helpdesk.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    Optional<Device> findByDeviceCode(String deviceCode);

    boolean existsByDeviceCode(String deviceCode);

    List<Device> findByStatus(String status);

    List<Device> findByDeviceNameContainingIgnoreCase(String keyword);
    long countByStatus(String status);
}
