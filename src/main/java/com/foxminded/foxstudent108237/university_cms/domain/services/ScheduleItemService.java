package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemEditDto;

import java.util.Optional;

public interface ScheduleItemService extends CrudService<ScheduleItem, Integer>, PaginationService<ScheduleItem> {

    ScheduleItem createScheduleItem(ScheduleItemCreateDto scheduleItemCreateDto);

    ScheduleItem update(Integer id, ScheduleItemEditDto scheduleItemEditDto);

    Optional<ScheduleItem> findByScheduleIdAndOrderItem(Integer scheduleId, Integer orderItem);

}
