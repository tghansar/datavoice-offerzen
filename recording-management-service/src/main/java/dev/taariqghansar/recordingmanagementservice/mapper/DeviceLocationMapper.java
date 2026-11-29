package dev.taariqghansar.recordingmanagementservice.mapper;

import dev.taariqghansar.recordingmanagementservice.consumer.message.DeviceLocationMessage;
import dev.taariqghansar.recordingmanagementservice.dto.DeviceLocationDto;
import dev.taariqghansar.recordingmanagementservice.entity.DeviceLocation;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Component;

@Component
public class DeviceLocationMapper {

    private static final int WGS_84_SRID = 4326;
    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), WGS_84_SRID);

    public DeviceLocation toEntity(DeviceLocationMessage message) {
        Point location = GEOMETRY_FACTORY.createPoint(new Coordinate(message.lon(), message.lat()));
        location.setSRID(WGS_84_SRID);

        return DeviceLocation.builder()
                .location(location)
                .deviceId(message.deviceId())
                .timestamp(message.timestamp())
                .build();
    }

    public DeviceLocationDto toDto(DeviceLocation entity) {
        return new DeviceLocationDto(
                entity.getId(),
                entity.getLocation().getY(),
                entity.getLocation().getX(),
                entity.getDeviceId(),
                entity.getTimestamp()
        );
    }
}
