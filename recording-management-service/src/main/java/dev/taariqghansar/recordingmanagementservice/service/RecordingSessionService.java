package dev.taariqghansar.recordingmanagementservice.service;

import dev.taariqghansar.recordingmanagementservice.dto.RecordingSessionDto;
import dev.taariqghansar.recordingmanagementservice.entity.RecordingSession;
import dev.taariqghansar.recordingmanagementservice.exception.RecordingNotFoundException;
import dev.taariqghansar.recordingmanagementservice.mapper.RecordingSessionMapper;
import dev.taariqghansar.recordingmanagementservice.repository.RecordingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class RecordingSessionService {

    private final RecordingSessionRepository recordingSessionRepository;
    private final RecordingSessionMapper recordingSessionMapper;
    private final RecordingSessionFileWriter recordingSessionFileWriter;

    public RecordingSessionDto create(RecordingSessionDto recordingSessionDto) {
        var entity = recordingSessionMapper.toEntity(recordingSessionDto);
        entity.setStartTime(OffsetDateTime.now());
        return recordingSessionMapper.toDto(recordingSessionRepository.save(entity));
    }

    @Transactional
    public void startSession(String deviceId, OffsetDateTime startTime) {
        if (recordingSessionRepository.findByDeviceIdAndIsSessionActiveTrue(deviceId).isPresent()) {
            log.warn("Ignoring start event for device {} because a session is already active", deviceId);
            return;
        }
        var entity = RecordingSession.builder()
                .eventType("StartRecording")
                .deviceId(deviceId)
                .isSessionActive(true)
                .startTime(startTime)
                .build();
        recordingSessionRepository.save(entity);
        recordingSessionFileWriter.startWriting(deviceId, startTime);
    }

    @Transactional
    public void stopSession(String deviceId, OffsetDateTime endTime) {
        var activeSession = recordingSessionRepository.findByDeviceIdAndIsSessionActiveTrue(deviceId);
        if (activeSession.isEmpty()) {
            log.warn("Ignoring stop event for device {} because no session is active", deviceId);
            return;
        }
        var entity = activeSession.get();
        entity.setEventType("StopRecording");
        entity.setIsSessionActive(false);
        entity.setEndTime(endTime);
        recordingSessionRepository.save(entity);
        recordingSessionFileWriter.stopWriting(deviceId);
    }

    public List<RecordingSessionDto> getAll() {
        return recordingSessionRepository.findAll()
                .stream()
                .map(recordingSessionMapper::toDto)
                .toList();
    }

    public RecordingSessionDto getById(Long id) {
        return recordingSessionMapper.toDto(findById(id));
    }

    public List<RecordingSessionDto> getByDeviceIdAndPeriod(
            String deviceId, OffsetDateTime startTime, OffsetDateTime endTime) {
        return recordingSessionRepository.findByDeviceIdAndStartTimeBetween(deviceId, startTime, endTime)
                .stream()
                .map(recordingSessionMapper::toDto)
                .toList();
    }

    public RecordingSessionDto update(Long id, RecordingSessionDto dto) {
        var entity = findById(id);
        recordingSessionMapper.updateEntityFromDto(dto, entity);
        return recordingSessionMapper.toDto(recordingSessionRepository.save(entity));
    }

    public void delete(Long id) {
        recordingSessionRepository.delete(findById(id));
    }

    private RecordingSession findById(Long id) {
        return recordingSessionRepository.findById(id)
                .orElseThrow(() -> new RecordingNotFoundException(
                        "Recording session not found with id: " + id
                ));
    }

}
