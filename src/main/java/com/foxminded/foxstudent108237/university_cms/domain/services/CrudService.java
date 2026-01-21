package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;

import java.util.Collection;
import java.util.Optional;

public interface CrudService<E, I> {

    Optional<E> findById(I id);

    E getById(I i) throws EntityNotFoundException;

    E save(E entity);

    void saveAll(Collection<E> entities);

    void deleteById(I id);
}
