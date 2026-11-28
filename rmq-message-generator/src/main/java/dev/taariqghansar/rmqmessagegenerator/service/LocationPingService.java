package dev.taariqghansar.rmqmessagegenerator.service;

import dev.taariqghansar.rmqmessagegenerator.dto.DeviceLocationDto;
import dev.taariqghansar.rmqmessagegenerator.producer.LocationPingProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocationPingService {

    private final LocationPingProducer locationEventProducer;

    public DeviceLocationDto publishLocation(DeviceLocationDto deviceLocation) {
        locationEventProducer.send(deviceLocation);
        return deviceLocation;
    }
}
