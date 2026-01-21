package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.ArrayList;
import java.util.List;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(
        scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class MajorRepositoryTest {

    @Autowired
    private MajorRepository majorRepository;

    @Test
    void findWithCoursesById() {
        Integer majorId = 1;

        List<Course> exceptedCourses = new ArrayList<>(List.of(
                new Course(1),
                new Course(2)
        ));
        Major excepted = new Major("M1");

        Major actual = majorRepository.findWithCoursesById(majorId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        List<Course> actualCourses = actual.getCourses();

        Assertions.assertEquals(exceptedCourses.size(), actualCourses.size());
        Assertions.assertIterableEquals(exceptedCourses, actualCourses);
    }

    @Test
    void findByName() {
        String name = "M1";

        Major excepted = new Major(name);

        Major major = majorRepository.findByName(name).orElseThrow();

        Assertions.assertEquals(excepted, major);
    }
}
