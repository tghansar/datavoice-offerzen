package dev.taariqghansar.recordingmanagementservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SpeechTranscriptionResponse(
        @JsonProperty("recording_id") String recordingId,
        String content
) {
}
