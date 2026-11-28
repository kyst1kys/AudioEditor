package com.nievierov.server.mapper;

import com.nievierov.server.dto.ProjectDto;
import com.nievierov.server.dto.ProjectUpdatedDto;
import com.nievierov.server.entity.Project;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProjectMapper {
    ProjectDto toDto(Project project);
    Project toEntity(ProjectDto projectDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(ProjectUpdatedDto projectUpdatedDto, @MappingTarget Project project);
}
