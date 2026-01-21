package com.foxminded.foxstudent108237.university_cms.domain.models.dto.person;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.IdentifiableDto;

public interface PersonIdentityDto extends IdentifiableDto {

    String username();

    String email();
}
