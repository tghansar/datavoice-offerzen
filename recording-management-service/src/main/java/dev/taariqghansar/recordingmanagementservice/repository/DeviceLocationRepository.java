package dev.taariqghansar.recordingmanagementservice.repository;

import dev.taariqghansar.recordingmanagementservice.entity.DeviceLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceLocationRepository extends JpaRepository<DeviceLocation, Long> {

    List<DeviceLocation> findByDeviceIdOrderByTimestampAsc(String deviceId);

    Optional<DeviceLocation> findFirstByDeviceIdOrderByTimestampDescIdDesc(String deviceId);
}
