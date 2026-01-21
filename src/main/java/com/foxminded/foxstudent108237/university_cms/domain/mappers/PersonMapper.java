package com.foxminded.foxstudent108237.university_cms.domain.mappers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.SimplePersonDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PersonMapper {

    Person toPerson(PersonCreateDto dto);

    PersonEditDto toPersonEditDto(Person person);

    SimplePersonDto toSimplePersonDto(Person person);

    void updateFromDto(PersonEditDto dto, @MappingTarget Person person);
}
