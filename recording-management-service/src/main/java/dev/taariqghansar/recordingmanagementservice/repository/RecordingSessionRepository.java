package dev.taariqghansar.recordingmanagementservice.repository;

import dev.taariqghansar.recordingmanagementservice.entity.RecordingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecordingSessionRepository extends JpaRepository<RecordingSession, Long> {

    Optional<RecordingSession> findByDeviceIdAndIsSessionActiveTrue(String deviceId);

    Optional<RecordingSession> findByCallId(String callId);
}
