package com.nievierov.server.mapper;

import com.nievierov.server.dto.AudioTrackDto;
import com.nievierov.server.dto.AudioTrackUpdatedDto;
import com.nievierov.server.entity.AudioTrack;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AudioTrackMapper {
    @Mapping(source="project.id", target="projectId")
    AudioTrackDto toDto(AudioTrack audioTrack);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(AudioTrackUpdatedDto audioTrackUpdatedDto, @MappingTarget AudioTrack audioTrack);
}
