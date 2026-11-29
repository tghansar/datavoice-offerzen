package dev.taariqghansar.recordingmanagementservice.service;

import dev.taariqghansar.recordingmanagementservice.dto.SpeechTranscriptionRequest;
import dev.taariqghansar.recordingmanagementservice.dto.SpeechTranscriptionResponse;
import dev.taariqghansar.recordingmanagementservice.entity.RecordingSession;
import dev.taariqghansar.recordingmanagementservice.exception.RecordingNotFoundException;
import dev.taariqghansar.recordingmanagementservice.repository.RecordingSessionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.Duration;

@Service
public class SecureSpeechService {

    private final RecordingSessionRepository recordingSessionRepository;
    private final ResourceLoader resourceLoader;
    private final String certificateLocation;
    private final String speechEndpoint;

    public SecureSpeechService(
            RecordingSessionRepository recordingSessionRepository,
            ResourceLoader resourceLoader,
            @Value("${secure-speech.ca-certificate-location:}") String certificateLocation,
            @Value("${secure-speech.endpoint:https://localhost:8443/transcribe}") String speechEndpoint) {
        this.recordingSessionRepository = recordingSessionRepository;
        this.resourceLoader = resourceLoader;
        this.certificateLocation = certificateLocation;
        this.speechEndpoint = speechEndpoint;
    }

    public SpeechTranscriptionResponse transcribe(SpeechTranscriptionRequest request) {
        validateRequest(request);
        RecordingSession recording = recordingSessionRepository.findByCallId(request.recordingId())
                .orElseThrow(() -> new RecordingNotFoundException(
                        "Recording not found with call ID: " + request.recordingId()));
        if (!Boolean.FALSE.equals(recording.getIsSessionActive())
                || !"StopRecording".equals(recording.getEventType())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Recording is not completed");
        }

        SpeechTranscriptionResponse response = callSpeechService(request);
        if (response == null
                || !request.recordingId().equals(response.recordingId())
                || response.content() == null
                || response.content().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Speech service returned an invalid transcription response");
        }

        recording.setSpeechContent(response.content());
        recordingSessionRepository.save(recording);
        return response;
    }

    private SpeechTranscriptionResponse callSpeechService(SpeechTranscriptionRequest request) {
        try {
            JdkClientHttpRequestFactory requestFactory =
                    new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                            .sslContext(createSslContext())
                            .connectTimeout(Duration.ofSeconds(10))
                            .build());
            requestFactory.setReadTimeout(Duration.ofSeconds(30));

            return RestClient.builder()
                    .requestFactory(requestFactory)
                    .build()
                    .post()
                    .uri(getSpeechEndpoint())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(SpeechTranscriptionResponse.class);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "HTTPS speech service request failed", exception);
        }
    }

    private SSLContext createSslContext() {
        if (certificateLocation.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Secure Speech CA certificate is not configured");
        }

        Resource certificateResource = resourceLoader.getResource(certificateLocation);
        if (!certificateResource.exists() || !certificateResource.isReadable()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Secure Speech CA certificate is unavailable");
        }

        try (var input = certificateResource.getInputStream()) {
            Certificate parsedCertificate = CertificateFactory.getInstance("X.509")
                    .generateCertificate(input);
            if (!(parsedCertificate instanceof X509Certificate certificate)) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE, "Configured Secure Speech certificate is not X.509");
            }
            if (certificate.getBasicConstraints() < 0) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE, "Configured Secure Speech certificate is not a CA");
            }

            KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
            trustStore.load(null, null);
            trustStore.setCertificateEntry("secure-speech-ca", certificate);

            TrustManagerFactory trustManagerFactory =
                    TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init(trustStore);

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustManagerFactory.getTrustManagers(), null);
            return sslContext;
        } catch (IOException | GeneralSecurityException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Unable to load Secure Speech CA certificate", exception);
        }
    }

    private URI getSpeechEndpoint() {
        try {
            URI endpoint = URI.create(speechEndpoint);
            if (!"https".equalsIgnoreCase(endpoint.getScheme())
                    || endpoint.getHost() == null
                    || endpoint.getUserInfo() != null) {
                throw new IllegalArgumentException("Endpoint must be an HTTPS URL without user information");
            }
            return endpoint;
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Secure Speech HTTPS endpoint is invalid", exception);
        }
    }

    private void validateRequest(SpeechTranscriptionRequest request) {
        if (request == null
                || request.recordingId() == null
                || request.recordingId().isBlank()
                || request.mediaPath() == null
                || request.mediaPath().isBlank()
                || request.language() == null
                || request.language().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "recording_id, media_path, and language are required");
        }
    }
}
