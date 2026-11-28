package dev.taariqghansar.rmqmessagegenerator.controller;

import dev.taariqghansar.rmqmessagegenerator.dto.DeviceLocationDto;
import dev.taariqghansar.rmqmessagegenerator.service.LocationPingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/locations")
@RequiredArgsConstructor
public class DeviceLocationController {

    private final LocationPingService locationPingService;

    @PostMapping
    public DeviceLocationDto publishLocation(@RequestBody DeviceLocationDto deviceLocation) {
        return locationPingService.publishLocation(deviceLocation);
    }
}
