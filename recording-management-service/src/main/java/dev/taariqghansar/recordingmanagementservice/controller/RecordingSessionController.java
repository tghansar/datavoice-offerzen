package dev.taariqghansar.recordingmanagementservice.controller;

import dev.taariqghansar.recordingmanagementservice.dto.RecordingSessionDto;
import dev.taariqghansar.recordingmanagementservice.service.RecordingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/recording-sessions")
@Tag(name = "Recording Sessions", description = "Manage recording sessions")
public class RecordingSessionController {

    private final RecordingSessionService recordingSessionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a recording session")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recording session created",
                    content = @Content(schema = @Schema(implementation = RecordingSessionDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public RecordingSessionDto create(@RequestBody RecordingSessionDto recordingSessionDto) {
        return recordingSessionService.create(recordingSessionDto);
    }

    @GetMapping
    @Operation(summary = "Get all recording sessions")
    @ApiResponse(responseCode = "200", description = "Recording sessions",
            content = @Content(array = @ArraySchema(
                    schema = @Schema(implementation = RecordingSessionDto.class))))
    public List<RecordingSessionDto> getAll() {
        return recordingSessionService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a recording session by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recording session found",
                    content = @Content(schema = @Schema(implementation = RecordingSessionDto.class))),
            @ApiResponse(responseCode = "404", description = "Recording session not found")
    })
    public RecordingSessionDto getById(
            @Parameter(description = "Recording session ID", example = "1")
            @PathVariable Long id) {
        return recordingSessionService.getById(id);
    }

    @GetMapping(value = "/device/{deviceId}", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Download the recording file for a device within a start-time range")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recording file download",
                    content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", format = "binary"))),
            @ApiResponse(responseCode = "400", description = "Start time must not be after end time"),
            @ApiResponse(responseCode = "404", description = "No recording file found in the requested range"),
            @ApiResponse(responseCode = "409", description = "Multiple files match; narrow the time range")
    })
    public ResponseEntity<Resource> getByDeviceIdAndPeriod(
            @Parameter(description = "Device ID", example = "device-id-8")
            @PathVariable("deviceId") String deviceId,
            @Parameter(description = "Inclusive start of the session start-time range",
                    example = "2026-11-26T00:12:00Z")
            @RequestParam OffsetDateTime startTime,
            @Parameter(description = "Inclusive end of the session start-time range",
                    example = "2026-11-27T00:12:45Z")
            @RequestParam OffsetDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startTime must be before or equal to endTime");
        }

        List<java.nio.file.Path> files =
                recordingSessionService.getRecordingFilesByDeviceIdAndPeriod(deviceId, startTime, endTime);
        if (files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No recording file found in the requested range");
        }
        if (files.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Multiple recording files match; narrow the time range");
        }

        var file = files.getFirst();
        var resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .contentLength(file.toFile().length())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(file.getFileName().toString()).build().toString())
                .body(resource);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a recording session")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recording session updated",
                    content = @Content(schema = @Schema(implementation = RecordingSessionDto.class))),
            @ApiResponse(responseCode = "404", description = "Recording session not found")
    })
    public RecordingSessionDto update(
            @Parameter(description = "Recording session ID", example = "1")
            @PathVariable Long id,
            @RequestBody RecordingSessionDto recordingSessionDto) {
        return recordingSessionService.update(id, recordingSessionDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a recording session")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recording session deleted"),
            @ApiResponse(responseCode = "404", description = "Recording session not found")
    })
    public void delete(
            @Parameter(description = "Recording session ID", example = "1")
            @PathVariable Long id) {
        recordingSessionService.delete(id);
    }
}
