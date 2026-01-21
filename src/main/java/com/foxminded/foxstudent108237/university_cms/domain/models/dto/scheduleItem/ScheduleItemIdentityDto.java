package com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.IdentifiableDto;

public interface ScheduleItemIdentityDto extends IdentifiableDto {

    Integer scheduleId();

    Integer orderItem();
}
