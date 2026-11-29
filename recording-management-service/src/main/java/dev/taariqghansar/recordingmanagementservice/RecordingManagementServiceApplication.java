package dev.taariqghansar.recordingmanagementservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RecordingManagementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecordingManagementServiceApplication.class, args);
    }

}
