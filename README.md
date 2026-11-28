# datavoice-offerzen
Assessment as part of the interview process for the DataVoice Senior Java Back-End Developer role

Steps to run

1) Run docker compose command to run the build

        docker compose up --build postgres rabbitmq rmq-message-generator recording-management-service

2) Access the following swagger ui:
http://localhost:8081/swagger-ui/index.html

3) Simulate start and stop events by entering the device id to the correct POST endpoint. Otherwise let the rmq-message-generator generate random values i.e.:

        {
            "deviceId":"device-id-8",
            "eventId":"147c2f73-3ace-48dd-88f9-e5b63f8c7222",
            "eventType":"StartRecording",
            "timestamp":"2026-11-26T13:09:58.044092671Z"
        }

    The deviceId value is random between device-id-1 to device-id-20 for easier tracking purpose in testing

4) Access the following swagger ui:
http://localhost:8082/swagger-ui/index.html

Recording session timestamp files are written every second while a session is active. When running locally, the output directory defaults to `recording-management-service/recordings`; configure it with `RECORDING_SESSIONS_OUTPUT_DIRECTORY`. Docker Compose stores these files in the persistent `recording-files` volume mounted at `/recordings`.