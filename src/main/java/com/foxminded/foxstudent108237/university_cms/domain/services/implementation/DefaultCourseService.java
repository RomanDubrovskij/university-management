package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.CourseMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.CourseService;
import com.foxminded.foxstudent108237.university_cms.domain.services.MajorService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.repositories.CourseRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.DisciplineRepository;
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
public class DefaultCourseService implements CourseService {

    private final CourseRepository courseRepository;
    private final DisciplineRepository disciplineRepository;
    private final MajorService majorService;
    private final CourseMapper courseMapper;

    @Autowired
    public DefaultCourseService(CourseRepository courseRepository, MajorService majorService,
                                DisciplineRepository disciplineRepository, CourseMapper courseMapper) {
        this.courseRepository = courseRepository;
        this.majorService = majorService;
        this.disciplineRepository = disciplineRepository;
        this.courseMapper = courseMapper;
    }

    @Override
    public Optional<Course> findById(Integer id) {
        return courseRepository.findById(id);
    }

    @Override
    public Course getById(Integer id) throws EntityNotFoundException {
        return courseRepository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
    }

    @Override
    @Transactional
    public Course save(Course course) {
        return courseRepository.save(course);
    }

    @Override
    @Transactional
    public void saveAll(Collection<Course> courses) {
        courseRepository.saveAll(courses);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        courseRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Course createCourse(CourseCreateDto courseCreateDto) {
        Major major = majorService.getByName(courseCreateDto.majorName());

        Course course = courseMapper.toCourseFromCreateDto(courseCreateDto);

        major.addCourse(course);

        return courseRepository.save(course);
    }

    @Override
    @Transactional
    public Course update(Integer id, CourseEditDto courseEditDto) {
        Course courseToUpdate = getById(id);

        if (!courseToUpdate.getMajor().getName().equals(courseEditDto.majorName())) {
            Major major = majorService.getByName(courseEditDto.majorName());
            courseToUpdate.setMajor(major);

            major.addCourse(courseToUpdate);
        }

        courseMapper.updateFromDto(courseEditDto, courseToUpdate);

        return courseToUpdate;
    }

    @Override
    @Transactional
    public Course addDiscipline(CourseDisciplineDto courseDisciplineDto) {
        Course course = courseRepository.findWithDisciplinesById(courseDisciplineDto.courseId())
                .orElseThrow(() -> new CourseNotFoundException(courseDisciplineDto.courseId()));
        Discipline discipline = disciplineRepository.findWithCoursesById(courseDisciplineDto.disciplineId())
                .orElseThrow(() -> new DisciplineNotFoundException(courseDisciplineDto.disciplineId()));

        course.addDiscipline(discipline);

        return course;
    }

    @Override
    @Transactional
    public Course removeDiscipline(CourseDisciplineDto courseDisciplineDto) {
        Course course = courseRepository.findWithDisciplinesById(courseDisciplineDto.courseId())
                .orElseThrow(() -> new CourseNotFoundException(courseDisciplineDto.courseId()));
        Discipline discipline = disciplineRepository.findWithCoursesById(courseDisciplineDto.disciplineId())
                .orElseThrow(() -> new DisciplineNotFoundException(courseDisciplineDto.disciplineId()));

        course.removeDiscipline(discipline);

        return course;
    }

    @Override
    public Optional<Course> findByYearOfStudyAndAcademicYearAndMajorName(Integer yearOfStudy, Integer academicYear, String majorName) {
        return courseRepository.findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName);
    }

    @Override
    public Optional<Course> findWithGroupsById(Integer id) {
        return courseRepository.findWithGroupsById(id);
    }

    @Override
    public Page<Course> findAll(Specification<Course> specification, Pageable pageable) {
        return courseRepository.findAll(specification, pageable);
    }
}
