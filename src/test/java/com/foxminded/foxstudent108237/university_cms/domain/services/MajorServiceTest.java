package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.MajorMapper;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.MajorMapperImpl;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MajorNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultMajorService;
import com.foxminded.foxstudent108237.university_cms.repositories.CourseRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.MajorRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.Optional;

@SpringBootTest(classes = DefaultMajorService.class)
@Import(MajorMapperImpl.class)
class MajorServiceTest {

    @Autowired
    MajorService majorService;

    @MockitoBean
    MajorRepository majorRepository;
    @MockitoBean
    CourseRepository courseRepository;
    @MockitoSpyBean
    MajorMapper majorMapper;

    private Integer id;
    private String name;

    @BeforeEach
    void setUp() {
        id = 1;
        name = "M1";
    }

    @Test
    void getByName_ifNameIsCorrect_shouldReturnMajor() {
        Major expected = new Major(name);

        Mockito.when(majorRepository.findByName(name)).thenReturn(Optional.of(expected));

        Major actual = majorService.getByName(name);

        Assertions.assertEquals(expected, actual);

        Mockito.verify(majorRepository, Mockito.times(1)).findByName(name);
    }

    @Test
    void getByName_ifNameIsIncorrect_shouldThrowMajorNotFoundException() {
        Mockito.when(majorRepository.findByName(name)).thenReturn(Optional.empty());

        Assertions.assertThrows(MajorNotFoundException.class, () -> majorService.getByName(name));

        Mockito.verify(majorRepository, Mockito.times(1)).findByName(name);
    }

    @Test
    void update_ifIdAndDtoIsCorrect_shouldUpdate() {
        MajorEditDto dto = new MajorEditDto(id, name);

        Major majorToUpdate = new Major("M2");

        Mockito.when(majorRepository.findById(id)).thenReturn(Optional.of(majorToUpdate));

        Major actual = majorService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.name(), actual.getName());

        Mockito.verify(majorRepository, Mockito.times(1)).findById(id);
        Mockito.verify(majorMapper, Mockito.times(1)).updateFromDto(dto, majorToUpdate);
    }

    @Test
    void update_ifIdIncorrect_shouldThrowMajorNotFoundException() {
        MajorEditDto dto = new MajorEditDto(id, name);

        Mockito.when(majorRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(MajorNotFoundException.class, () -> majorService.update(id, dto));

        Mockito.verify(majorRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void findByName_ifNameIsCorrect_shouldReturnMajor() {
        Major expected = new Major(name);

        Mockito.when(majorRepository.findByName(name)).thenReturn(Optional.of(expected));

        Major actual = majorService.findByName(name).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(majorRepository, Mockito.times(1)).findByName(name);
    }

    @Test
    void findByName_ifNameIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(majorRepository.findByName(name)).thenReturn(Optional.empty());

        Optional<Major> actual = majorService.findByName(name);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(majorRepository, Mockito.times(1)).findByName(name);
    }
}
