package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.DisciplineMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.DisciplineService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.TeacherNotFoundException;
import com.foxminded.foxstudent108237.university_cms.repositories.CourseRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.DisciplineRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.TeacherRepository;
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
public class DefaultDisciplineService implements DisciplineService {

    private final DisciplineRepository disciplineRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final DisciplineMapper disciplineMapper;

    @Autowired
    public DefaultDisciplineService(DisciplineRepository disciplineRepository, CourseRepository courseRepository,
                                    TeacherRepository teacherRepository, DisciplineMapper disciplineMapper) {
        this.disciplineRepository = disciplineRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.disciplineMapper = disciplineMapper;
    }

    @Override
    public Optional<Discipline> findById(Integer id) {
        return disciplineRepository.findById(id);
    }

    @Override
    public Page<Discipline> findAll(Specification<Discipline> specification, Pageable pageable) {
        return disciplineRepository.findAll(specification, pageable);
    }

    @Override
    public Discipline getById(Integer id) throws EntityNotFoundException {
        return disciplineRepository.findById(id).orElseThrow(() -> new DisciplineNotFoundException(id));
    }

    @Override
    @Transactional
    public Discipline save(Discipline discipline) {
        return disciplineRepository.save(discipline);
    }

    @Override
    @Transactional
    public void saveAll(Collection<Discipline> disciplines) {
        disciplineRepository.saveAll(disciplines);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        disciplineRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Discipline update(Integer id, DisciplineDto disciplineDto) {
        Discipline disciplineToUpdate = getById(id);

        disciplineMapper.updateFromDto(disciplineDto, disciplineToUpdate);

        return disciplineToUpdate;
    }

    @Override
    @Transactional
    public Discipline addCourse(Integer disciplineId, Integer courseId) {
        Discipline discipline = disciplineRepository.findWithCoursesById(disciplineId)
                .orElseThrow(() -> new DisciplineNotFoundException(disciplineId));
        Course course = courseRepository.findWithDisciplinesById(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));

        discipline.addCourse(course);

        return discipline;
    }

    @Override
    @Transactional
    public Discipline removeCourse(Integer disciplineId, Integer courseId) {
        Discipline discipline = disciplineRepository.findWithCoursesById(disciplineId)
                .orElseThrow(() -> new DisciplineNotFoundException(disciplineId));
        Course course = courseRepository.findWithDisciplinesById(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));

        discipline.removeCourse(course);

        return discipline;
    }

    @Override
    @Transactional
    public Discipline addTeacher(Integer disciplineId, Integer teacherId) {
        Discipline discipline = disciplineRepository.findWithTeachersById(disciplineId)
                .orElseThrow(() -> new DisciplineNotFoundException(disciplineId));
        Teacher teacher = teacherRepository.findWithDisciplinesById(teacherId)
                .orElseThrow(() -> new TeacherNotFoundException(teacherId));

        discipline.addTeacher(teacher);

        return discipline;
    }

    @Override
    @Transactional
    public Discipline removeTeacher(Integer disciplineId, Integer teacherId) {
        Discipline discipline = disciplineRepository.findWithTeachersById(disciplineId)
                .orElseThrow(() -> new DisciplineNotFoundException(disciplineId));
        Teacher teacher = teacherRepository.findWithDisciplinesById(teacherId)
                .orElseThrow(() -> new TeacherNotFoundException(teacherId));

        discipline.removeTeacher(teacher);

        return discipline;
    }

    @Override
    public Optional<Discipline> findByName(String name) {
        return disciplineRepository.findByName(name);
    }

    @Override
    public Optional<Discipline> findWithCoursesById(Integer id) {
        return disciplineRepository.findWithCoursesById(id);
    }

    @Override
    public Optional<Discipline> findWithTeachersById(Integer id) {
        return disciplineRepository.findWithTeachersById(id);
    }
}
