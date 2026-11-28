package dev.taariqghansar.recordingmanagementservice.service;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RecordingSessionFileWriter {

    private static final DateTimeFormatter FILE_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmmss.SSSSSSSSSxx");
    private final Path outputDirectory;
    private final ConcurrentHashMap<String, WriterTask> activeWriters = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                var thread = new Thread(runnable, "recording-session-file-writer");
                thread.setDaemon(true);
                return thread;
            });

    public RecordingSessionFileWriter(@Value("${recording.sessions.output-directory:./recordings}") Path outputDirectory) {
        this.outputDirectory = outputDirectory;
    }

    public synchronized void startWriting(String deviceId, OffsetDateTime startTime) {
        if (activeWriters.containsKey(deviceId)) {
            return;
        }

        Path file = outputDirectory.resolve(fileName(deviceId, startTime));
        try {
            Files.createDirectories(outputDirectory);
            Files.writeString(file, startTime + System.lineSeparator(),
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create recording session file: " + file, exception);
        }

        var task = new WriterTask(deviceId, file);
        try {
            task.future = scheduler.scheduleAtFixedRate(task, 1, 1, TimeUnit.SECONDS);
            activeWriters.put(deviceId, task);
        } catch (RuntimeException exception) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
        log.info("Started writing recording timestamps to {}", file);
    }

    public synchronized void stopWriting(String deviceId) {
        WriterTask task = activeWriters.remove(deviceId);
        if (task != null) {
            task.stop();
            log.info("Stopped writing recording timestamps for device {}", deviceId);
        }
    }

    @PreDestroy
    public void shutdown() {
        activeWriters.keySet().forEach(this::stopWriting);
        scheduler.shutdownNow();
    }

    private String fileName(String deviceId, OffsetDateTime startTime) {
        String safeDeviceId = deviceId.replaceAll("[^A-Za-z0-9_-]", "_");
        return safeDeviceId + "_" + FILE_TIMESTAMP_FORMAT.format(startTime) + ".txt";
    }

    private final class WriterTask implements Runnable {
        private final String deviceId;
        private final Path file;
        private volatile boolean stopped;
        private ScheduledFuture<?> future;

        private WriterTask(String deviceId, Path file) {
            this.deviceId = deviceId;
            this.file = file;
        }

        @Override
        public synchronized void run() {
            if (stopped) {
                return;
            }
            try {
                Files.writeString(file, OffsetDateTime.now() + System.lineSeparator(),
                        StandardOpenOption.APPEND);
            } catch (IOException exception) {
                stopped = true;
                activeWriters.remove(deviceId, this);
                future.cancel(false);
                log.error("Stopped writing recording timestamps to {}", file, exception);
            }
        }

        private synchronized void stop() {
            stopped = true;
            future.cancel(false);
        }
    }
}
