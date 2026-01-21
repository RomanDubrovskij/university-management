package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.student.StudentCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.PersonService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.StudentNotFoundException;
import com.foxminded.foxstudent108237.university_cms.repositories.StudentRepository;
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
public class DefaultStudentService implements StudentService {

    private final StudentRepository studentRepository;
    private final PersonService personService;

    @Autowired
    public DefaultStudentService(StudentRepository studentRepository, PersonService personService) {
        this.studentRepository = studentRepository;
        this.personService = personService;
    }

    @Override
    public Optional<Student> findById(Integer id) {
        return studentRepository.findById(id);
    }

    @Override
    public Page<Student> findAll(Specification<Student> specification, Pageable pageable) {
        return studentRepository.findAll(specification, pageable);
    }

    @Override
    public Student getById(Integer id) throws EntityNotFoundException {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Override
    @Transactional
    public Student save(Student student) {
        return studentRepository.save(student);
    }

    @Override
    @Transactional
    public void saveAll(Collection<Student> students) {
        studentRepository.saveAll(students);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        Student student = getById(id);

        Person person = student.getPerson();

        person.setStudent(null);
        person.removeAuthority(Authority.STUDENT);

        studentRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Student createStudent(StudentCreateDto studentCreateDto) {
        Person person = personService.getByUsername(studentCreateDto.username());

        Student student = new Student();
        student.setPerson(person);

        person.setStudent(student);
        person.addAuthority(Authority.STUDENT);

        return studentRepository.save(student);
    }

    @Override
    public Student getByPersonUsername(String personUsername) throws StudentNotFoundException {
        return studentRepository.findByPersonUsername(personUsername).orElseThrow(() -> new StudentNotFoundException(personUsername));
    }

    @Override
    public Optional<Student> findByPersonUsername(String personUsername) {
        return studentRepository.findByPersonUsername(personUsername);
    }

    @Override
    public Optional<Student> findWithMembershipsByPersonUsername(String personUsername) {
        return studentRepository.findWithMembershipsByPersonUsername(personUsername);
    }
}
