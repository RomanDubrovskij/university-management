package com.foxminded.foxstudent108237.university_cms.domain.models.dto.group;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.IdentifiableDto;

public interface GroupIdentityDto extends IdentifiableDto {

    String name();

    Integer number();

    Integer courseId();
}
