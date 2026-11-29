package dev.taariqghansar.recordingmanagementservice.controller;

import dev.taariqghansar.recordingmanagementservice.dto.SpeechTranscriptionRequest;
import dev.taariqghansar.recordingmanagementservice.dto.SpeechTranscriptionResponse;
import dev.taariqghansar.recordingmanagementservice.service.SecureSpeechService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/secure-speech")
@Tag(name = "Secure Speech", description = "Secure speech operations")
public class SecureSpeechController {

    private final ResourceLoader resourceLoader;
    private final String certificateLocation;
    private final SecureSpeechService secureSpeechService;

    public SecureSpeechController(
            ResourceLoader resourceLoader,
            @Value("${secure-speech.ca-certificate-location:}") String certificateLocation,
            SecureSpeechService secureSpeechService) {
        this.resourceLoader = resourceLoader;
        this.certificateLocation = certificateLocation;
        this.secureSpeechService = secureSpeechService;
    }

    @PostMapping("/transcriptions")
    @Operation(summary = "Transcribe and summarize a completed recording over trusted HTTPS")
    @ApiResponse(responseCode = "200", description = "Combined transcription and summary returned")
    @ApiResponse(responseCode = "400", description = "Required request fields are missing")
    @ApiResponse(responseCode = "404", description = "Recording was not found")
    @ApiResponse(responseCode = "409", description = "Recording is not completed")
    @ApiResponse(responseCode = "502", description = "HTTPS speech service request failed")
    @ApiResponse(responseCode = "503", description = "CA certificate or HTTPS endpoint is not configured")
    public SpeechTranscriptionResponse transcribe(@RequestBody SpeechTranscriptionRequest request) {
        return secureSpeechService.transcribe(request);
    }

    @GetMapping(value = "/certificate", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Download the CA certificate used to trust the speech service")
    @ApiResponse(responseCode = "200", description = "CA certificate in PEM format")
    @ApiResponse(responseCode = "503", description = "CA certificate is not configured or available")
    public ResponseEntity<String> getCertificate() {
        if (certificateLocation.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Secure Speech certificate is not configured");
        }

        Resource certificate = resourceLoader.getResource(certificateLocation);
        if (!certificate.exists() || !certificate.isReadable()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Secure Speech certificate is unavailable");
        }

        try (var inputStream = certificate.getInputStream()) {
            String pem = new String(inputStream.readAllBytes(), StandardCharsets.US_ASCII);
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"secure-speech-ca.crt\"")
                    .body(pem);
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Unable to read Secure Speech certificate", exception);
        }
    }
}
