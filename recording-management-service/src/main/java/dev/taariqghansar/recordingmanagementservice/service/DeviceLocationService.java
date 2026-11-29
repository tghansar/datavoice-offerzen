package dev.taariqghansar.recordingmanagementservice.service;

import dev.taariqghansar.recordingmanagementservice.consumer.message.DeviceLocationMessage;
import dev.taariqghansar.recordingmanagementservice.dto.DeviceLocationDto;
import dev.taariqghansar.recordingmanagementservice.mapper.DeviceLocationMapper;
import dev.taariqghansar.recordingmanagementservice.repository.DeviceLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RequiredArgsConstructor
@Service
public class DeviceLocationService {

    private final DeviceLocationRepository deviceLocationRepository;
    private final DeviceLocationMapper deviceLocationMapper;

    @Transactional
    public DeviceLocationDto save(DeviceLocationMessage message) {
        return deviceLocationMapper.toDto(
                deviceLocationRepository.save(deviceLocationMapper.toEntity(message)));
    }

    @Transactional(readOnly = true)
    public List<DeviceLocationDto> getAll() {
        return deviceLocationRepository.findAll()
                .stream()
                .map(deviceLocationMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DeviceLocationDto> getByDeviceId(String deviceId) {
        return deviceLocationRepository.findByDeviceIdOrderByTimestampAsc(deviceId)
                .stream()
                .map(deviceLocationMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public DeviceLocationDto getLastKnownLocation(String deviceId) {
        return deviceLocationRepository
                .findFirstByDeviceIdOrderByTimestampDescIdDesc(deviceId)
                .map(deviceLocationMapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No device location found for device: " + deviceId));
    }
}
