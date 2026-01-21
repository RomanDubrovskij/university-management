package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MajorNotFoundException;

import java.util.Optional;

public interface MajorService extends CrudService<Major, Integer>, PaginationService<Major> {

    Major update(Integer id, MajorEditDto majorEditDto);

    Major getByName(String name) throws MajorNotFoundException;

    Optional<Major> findByName(String name);
}
