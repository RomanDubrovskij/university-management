package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.Optional;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(
        scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class PersonRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    @Test
    void findByUsername() {
        String username = "UN1";

        Person excepted = new Person(username);

        Optional<Person> optionalPerson = personRepository.findByUsername(username);

        Assertions.assertTrue(optionalPerson.isPresent());

        Person actual = optionalPerson.get();

        Assertions.assertEquals(excepted, actual);
    }

    @Test
    void findByEmail() {
        String email = "E1@email.org";

        Person excepted = new Person("UN1");
        excepted.setEmail(email);

        Optional<Person> optionalPerson = personRepository.findByEmail(email);

        Assertions.assertTrue(optionalPerson.isPresent());

        Person actual = optionalPerson.get();

        Assertions.assertEquals(excepted, actual);
    }
}
