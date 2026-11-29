package dev.taariqghansar.recordingmanagementservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@Table(schema = "recording_management", name = "recording_session")
@Entity
public class RecordingSession {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "recording_session_seq")
    @SequenceGenerator(
            name = "recording_session_seq",
            sequenceName = "recording_session_sequence",
            schema = "recording_management",
            allocationSize = 1
    )
    private Long id;
    private String eventType;
    private String deviceId;
    private Boolean isSessionActive;
    private String callId;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;

    @Column(name = "speech_content", columnDefinition = "TEXT")
    private String speechContent;
}
