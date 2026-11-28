package dev.taariqghansar.recordingmanagementservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordingSessionFileWriterTest {

    @TempDir
    Path outputDirectory;

    @Test
    void writesTimestampEverySecondAndStopsForDevice() throws Exception {
        var writer = new RecordingSessionFileWriter(outputDirectory);
        var startTime = OffsetDateTime.parse("2026-11-27T12:00:00Z");
        try {
            writer.startWriting("device/one", startTime);
            Path file;
            try (var files = Files.list(outputDirectory)) {
                file = files.findFirst().orElseThrow();
            }

            assertTrue(file.getFileName().toString().startsWith("device_one_"));
            assertEquals(startTime.toString(), Files.readAllLines(file).getFirst());
            assertEquals(
                    List.of(file),
                    writer.findRecordingFiles("device/one", startTime.minusSeconds(1), startTime.plusSeconds(1))
            );
            assertTrue(writer.findRecordingFiles(
                    "another-device", startTime.minusSeconds(1), startTime.plusSeconds(1)).isEmpty());
            waitForLineCount(file, 2);

            writer.stopWriting("device/one");
            var lineCountAfterStop = Files.readAllLines(file).size();
            Thread.sleep(1_100);

            assertEquals(lineCountAfterStop, Files.readAllLines(file).size());
        } finally {
            writer.shutdown();
        }
    }

    private void waitForLineCount(Path file, int expectedCount) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (Files.readAllLines(file).size() < expectedCount && System.nanoTime() < deadline) {
            Thread.sleep(50);
        }
        assertTrue(Files.readAllLines(file).size() >= expectedCount);
    }
}
