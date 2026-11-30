# datavoice-offerzen

Assessment as part of the interview process for the **DataVoice Senior Java Back-End Developer** role.

## Getting Started

### 1. Build and run the services

Run the following from the root directory of the repository:

```bash
docker compose up --build postgres rabbitmq rmq-message-generator recording-management-service
```

### 2. Open the message generator Swagger UI

Access the `rmq-message-generator` service's Swagger docs ([Swagger UI](http://localhost:8081/swagger-ui/index.html)).

### 3. Simulate start and stop events

Simulate events by entering a device ID in the appropriate `POST` endpoint. Otherwise, let `rmq-message-generator` generate random values, for example:

```json
{
  "deviceId": "device-id-8",
  "eventId": "147c2f73-3ace-48dd-88f9-e5b63f8c7222",
  "eventType": "StartRecording",
  "timestamp": "2026-11-26T13:09:58.044092671Z"
}
```

> **Note:** The `deviceId` is randomly chosen between `device-id-1` and `device-id-20` to make tracking easier during testing.

### 4. Open the recording management Swagger UI

Access the `recording-management-service` Swagger docs ([Swagger UI](http://localhost:8082/swagger-ui/index.html)).

Recording session timestamp files are written every second while a session is active.

- **Local run:** the output directory defaults to `recording-management-service/recordings`.
- **Docker Compose:** files are stored in the persistent `recording-files` volume, mounted at `/recordings`.

### 5. Secure Speech Integration

Access the `recording-management-service` Swagger docs ([Swagger UI](http://localhost:8082/swagger-ui/index.html)).

### `GET /secure-speech/certificate`

Serves the configured CA certificate.

### `POST /secure-speech/transcriptions`

Accepts `recording_id`, `media_path`, and `language`. It then:

1. Verifies the recording is completed.
2. Calls the configured HTTPS speech service, using a trust store containing only the configured CA.
3. Saves the combined result in `speech_content` within the response.