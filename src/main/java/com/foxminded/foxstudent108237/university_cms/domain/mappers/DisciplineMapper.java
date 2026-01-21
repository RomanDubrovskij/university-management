package com.foxminded.foxstudent108237.university_cms.domain.mappers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DisciplineMapper {


    Discipline toDiscipline(DisciplineDto dto);
    Discipline toDisciplineFromCreateDto(DisciplineCreateDto dto);

    DisciplineDto toDisciplineDto(Discipline discipline);

    void updateFromDto(DisciplineDto dto, @MappingTarget Discipline discipline);
}
