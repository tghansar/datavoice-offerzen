package dev.taariqghansar.recordingmanagementservice.controller;

import dev.taariqghansar.recordingmanagementservice.dto.DeviceLocationDto;
import dev.taariqghansar.recordingmanagementservice.service.DeviceLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/device-locations")
@Tag(name = "Device Locations", description = "Read persisted device location pings")
public class DeviceLocationController {

    private final DeviceLocationService deviceLocationService;

    @GetMapping
    @Operation(summary = "Get all device location pings")
    @ApiResponse(responseCode = "200", description = "Device locations",
            content = @Content(array = @ArraySchema(
                    schema = @Schema(implementation = DeviceLocationDto.class))))
    public List<DeviceLocationDto> getAll() {
        return deviceLocationService.getAll();
    }

    @GetMapping("/device/{deviceId}")
    @Operation(summary = "Get location pings for a device")
    @ApiResponse(responseCode = "200", description = "Device locations in timestamp order",
            content = @Content(array = @ArraySchema(
                    schema = @Schema(implementation = DeviceLocationDto.class))))
    public List<DeviceLocationDto> getByDeviceId(
            @Parameter(description = "Device ID", example = "device-id-8")
            @PathVariable String deviceId) {
        return deviceLocationService.getByDeviceId(deviceId);
    }

    @GetMapping("/device/{deviceId}/last-known")
    @Operation(summary = "Get a device's most recent location")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Last known device location",
                    content = @Content(schema = @Schema(implementation = DeviceLocationDto.class))),
            @ApiResponse(responseCode = "404", description = "No location found for the device")
    })
    public DeviceLocationDto getLastKnownLocation(
            @Parameter(description = "Device ID", example = "device-id-8")
            @PathVariable String deviceId) {
        return deviceLocationService.getLastKnownLocation(deviceId);
    }

}
