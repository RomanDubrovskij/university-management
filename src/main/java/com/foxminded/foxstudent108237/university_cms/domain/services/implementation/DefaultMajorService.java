package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.MajorMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.MajorService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MajorNotFoundException;
import com.foxminded.foxstudent108237.university_cms.repositories.MajorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DefaultMajorService implements MajorService {

    private final MajorRepository majorRepository;
    private final MajorMapper majorMapper;

    @Autowired
    public DefaultMajorService(MajorRepository majorRepository, MajorMapper majorMapper) {
        this.majorRepository = majorRepository;
        this.majorMapper = majorMapper;
    }

    @Override
    public Optional<Major> findById(Integer id) {
        return majorRepository.findById(id);
    }

    @Override
    public Page<Major> findAll(Specification<Major> specification, Pageable pageable) {
        return majorRepository.findAll(specification, pageable);
    }

    @Override
    public Major getById(Integer id) throws EntityNotFoundException {
        return majorRepository.findById(id).orElseThrow(() -> new MajorNotFoundException(id));
    }

    @Override
    @Transactional
    public Major save(Major major) {
        return majorRepository.save(major);
    }

    @Override
    @Transactional
    public void saveAll(Collection<Major> majors) {
        majorRepository.saveAll(majors);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        majorRepository.deleteById(id);
    }

    @Override
    public Major getByName(String name) throws EntityNotFoundException {
        return majorRepository.findByName(name).orElseThrow(() -> new MajorNotFoundException(name));
    }

    @Override
    @Transactional
    public Major update(Integer id, MajorEditDto majorEditDto) {
        Major majorToUpdate = getById(id);

        majorMapper.updateFromDto(majorEditDto, majorToUpdate);

        return majorToUpdate;
    }

    @Override
    public Optional<Major> findByName(String name) {
        return majorRepository.findByName(name);
    }
}
