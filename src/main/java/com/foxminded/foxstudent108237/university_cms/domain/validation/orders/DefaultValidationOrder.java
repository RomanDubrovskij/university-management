package com.foxminded.foxstudent108237.university_cms.domain.validation.orders;

import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.GroupSequence;
import jakarta.validation.groups.Default;

@GroupSequence({Default.class, Unique.class})
public interface DefaultValidationOrder {
}
