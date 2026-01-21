package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(
        scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class CourseRepositoryTest {

    @Autowired
    private CourseRepository courseRepository;

    @Test
    void findWithGroupsById() {
        Integer courseId = 1;

        List<Group> exceptedGroups = new ArrayList<>(List.of(
                new Group("G1", 1),
                new Group("G1", 2)
        ));

        Course excepted = new Course(courseId);

        Course actual = courseRepository.findWithGroupsById(courseId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        List<Group> actualGroups = actual.getGroups();

        Assertions.assertEquals(exceptedGroups.size(), actualGroups.size());
        Assertions.assertIterableEquals(exceptedGroups, actualGroups);
    }

    @Test
    void findWithDisciplinesById() {
        Integer courseId = 1;

        Set<Discipline> exceptedDisciplines = new HashSet<>(Set.of(
                new Discipline("DN1"),
                new Discipline("DN2"),
                new Discipline("DN3"),
                new Discipline("DN4"),
                new Discipline("DN5")
        ));

        Course excepted = new Course(courseId);

        Course actual = courseRepository.findWithDisciplinesById(courseId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        Set<Discipline> actualDisciplines = actual.getDisciplines();

        Assertions.assertEquals(exceptedDisciplines.size(), actualDisciplines.size());
        Assertions.assertIterableEquals(exceptedDisciplines, actualDisciplines);
    }

    @Test
    void findByYearOfStudyAndAcademicYearAndMajorName() {
        Integer yearOfStudy = 2001;
        Integer academicYear = 1;
        String majorName = "M1";

        Course excepted = new Course(1);

        Course actual = courseRepository.findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName).orElseThrow();

        Assertions.assertEquals(excepted, actual);
    }
}
