package dev.taariqghansar.recordingmanagementservice.mapper;

import dev.taariqghansar.recordingmanagementservice.dto.RecordingSessionDto;
import dev.taariqghansar.recordingmanagementservice.entity.RecordingSession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RecordingSessionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "startTime", ignore = true)
    @Mapping(target = "speechContent", ignore = true)
    RecordingSession toEntity(RecordingSessionDto recordingSessionDto);

    RecordingSessionDto toDto(RecordingSession recordingSession);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "startTime", ignore = true)
    @Mapping(target = "speechContent", ignore = true)
    void updateEntityFromDto(RecordingSessionDto recordingSessionDto,
                             @MappingTarget RecordingSession recordingSession);
}
