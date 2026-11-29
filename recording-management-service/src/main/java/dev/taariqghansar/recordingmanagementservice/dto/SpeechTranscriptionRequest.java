package dev.taariqghansar.recordingmanagementservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SpeechTranscriptionRequest(
        @JsonProperty("recording_id") String recordingId,
        @JsonProperty("media_path") String mediaPath,
        String language
) {
}
