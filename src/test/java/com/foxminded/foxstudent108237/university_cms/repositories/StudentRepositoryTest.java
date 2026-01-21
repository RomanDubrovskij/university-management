package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(
        scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void findByPersonId() {
        Integer personId = 1;

        Student excepted = new Student(1);

        Student actual = studentRepository.findByPersonId(personId).orElseThrow();

        Assertions.assertEquals(excepted, actual);
    }

    @Test
    void findByPersonUsername() {
        String personUsername = "UN1";

        Student excepted = new Student(1);

        Student actual = studentRepository.findByPersonUsername(personUsername).orElseThrow();

        Assertions.assertEquals(excepted, actual);
    }

    @Test
    void findWithMembershipsByPersonUsername() {
        String personUsername = "UN1";

        Student excepted = new Student(1);

        Student actual = studentRepository.findWithMembershipsByPersonUsername(personUsername).orElseThrow();

        Assertions.assertEquals(excepted, actual);
        Assertions.assertFalse(actual.getMemberships().isEmpty());
    }
}
