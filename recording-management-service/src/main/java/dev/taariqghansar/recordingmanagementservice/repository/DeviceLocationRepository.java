package dev.taariqghansar.recordingmanagementservice.repository;

import dev.taariqghansar.recordingmanagementservice.entity.DeviceLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceLocationRepository extends JpaRepository<DeviceLocation, Long> {

    List<DeviceLocation> findByDeviceIdOrderByTimestampAsc(String deviceId);
}
