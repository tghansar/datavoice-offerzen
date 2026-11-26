package dev.taariqghansar.rmqmessagegenerator.controller;

import dev.taariqghansar.rmqmessagegenerator.dto.RecordingDto;
import dev.taariqghansar.rmqmessagegenerator.service.RecordingEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("recordings")
@RequiredArgsConstructor
public class RecordingEventController {

    private final RecordingEventService recordingEventService;

    @PostMapping("/start/{deviceId}")
    public RecordingDto startRecordingEvent(@PathVariable String deviceId) {
        return recordingEventService.startRecordingEvent(deviceId);
    }

    @PostMapping("/stop/{deviceId}")
    public RecordingDto stopRecordingEvent(@PathVariable String deviceId) {
        return recordingEventService.stopRecordingEvent(deviceId);
    }
}
