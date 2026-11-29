package dev.taariqghansar.recordingmanagementservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "recording_management", name = "device_location")
@Entity
public class DeviceLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "device_location_seq")
    @SequenceGenerator(
            name = "device_location_seq",
            sequenceName = "device_location_sequence",
            schema = "recording_management",
            allocationSize = 1
    )
    private Long id;

    @Column(name = "location", columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point location;

    @Column(nullable = false)
    private String deviceId;

    @Column(name = "recorded_at", nullable = false)
    private OffsetDateTime timestamp;
}
