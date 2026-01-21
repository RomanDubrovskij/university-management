package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.PersonService;
import com.foxminded.foxstudent108237.university_cms.domain.services.TeacherService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.TeacherNotFoundException;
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
public class DefaultTeacherService implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final DisciplineRepository disciplineRepository;
    private final PersonService personService;

    @Autowired
    public DefaultTeacherService(TeacherRepository teacherRepository, PersonService personService,
                                 DisciplineRepository disciplineRepository) {
        this.teacherRepository = teacherRepository;
        this.personService = personService;
        this.disciplineRepository = disciplineRepository;
    }

    @Override
    public Optional<Teacher> findById(Integer id) {
        return teacherRepository.findById(id);
    }

    @Override
    public Page<Teacher> findAll(Specification<Teacher> specification, Pageable pageable) {
        return teacherRepository.findAll(specification, pageable);
    }

    @Override
    public Teacher getById(Integer id) throws EntityNotFoundException {
        return teacherRepository.findById(id).orElseThrow(() -> new TeacherNotFoundException(id));
    }

    @Override
    @Transactional
    public Teacher save(Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    @Override
    @Transactional
    public void saveAll(Collection<Teacher> teachers) {
        teacherRepository.saveAll(teachers);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        Teacher teacher = getById(id);

        Person person = teacher.getPerson();

        person.setTeacher(null);
        person.removeAuthority(Authority.TEACHER);

        teacherRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Teacher createTeacher(TeacherCreateDto teacherCreateDto) {
        Person person = personService.getByUsername(teacherCreateDto.username());

        Teacher teacher = new Teacher();
        teacher.setPerson(person);

        person.setTeacher(teacher);
        person.addAuthority(Authority.TEACHER);

        return teacherRepository.save(teacher);
    }

    @Override
    @Transactional
    public Teacher addDiscipline(TeacherDisciplineDto teacherDisciplineDto) {
        Teacher teacher = teacherRepository.findWithDisciplinesById(teacherDisciplineDto.teacherId())
                .orElseThrow(() -> new TeacherNotFoundException(teacherDisciplineDto.teacherId()));
        Discipline discipline = disciplineRepository.findWithTeachersById(teacherDisciplineDto.disciplineId())
                .orElseThrow(() -> new DisciplineNotFoundException(teacherDisciplineDto.disciplineId()));

        teacher.addDiscipline(discipline);

        return teacher;
    }

    @Override
    @Transactional
    public Teacher removeDiscipline(TeacherDisciplineDto teacherDisciplineDto) {
        Teacher teacher = teacherRepository.findWithDisciplinesById(teacherDisciplineDto.teacherId())
                .orElseThrow(() -> new TeacherNotFoundException(teacherDisciplineDto.teacherId()));
        Discipline discipline = disciplineRepository.findWithTeachersById(teacherDisciplineDto.disciplineId())
                .orElseThrow(() -> new DisciplineNotFoundException(teacherDisciplineDto.disciplineId()));

        teacher.removeDiscipline(discipline);

        return teacher;
    }

    @Override
    public Optional<Teacher> findByPersonUsername(String username) {
        return teacherRepository.findByPersonUsername(username);
    }
}
