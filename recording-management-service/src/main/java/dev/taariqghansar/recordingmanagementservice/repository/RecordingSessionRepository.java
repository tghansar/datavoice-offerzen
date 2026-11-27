package dev.taariqghansar.recordingmanagementservice.repository;

import dev.taariqghansar.recordingmanagementservice.entity.RecordingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecordingSessionRepository extends JpaRepository<RecordingSession, Long> {

    Optional<RecordingSession> findByDeviceIdAndIsSessionActiveTrue(String deviceId);

    List<RecordingSession> findByDeviceIdAndStartTimeBetween(
            String deviceId, OffsetDateTime startTime, OffsetDateTime endTime);
}
