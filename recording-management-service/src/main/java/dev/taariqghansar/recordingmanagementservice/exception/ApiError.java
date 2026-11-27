package dev.taariqghansar.recordingmanagementservice.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss 'UTC'XXX");

    private final String message;
    private final String path;
    private final OffsetDateTime timestamp;
    private List<String> errors; // optional (validation errors)

    public String getTimestamp() {
        return timestamp != null ? timestamp.format(DATE_TIME_FORMAT) : null;
    }
}