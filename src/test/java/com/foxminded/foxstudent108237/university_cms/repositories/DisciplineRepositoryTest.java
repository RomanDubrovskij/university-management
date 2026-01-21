package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(
        scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class DisciplineRepositoryTest {

    @Autowired
    private DisciplineRepository disciplineRepository;

    @Test
    void findByName() {
        String name = "DN1";

        Discipline excepted = new Discipline(name);

        Optional<Discipline> optionalDiscipline = disciplineRepository.findByName(name);

        Assertions.assertTrue(optionalDiscipline.isPresent());

        Discipline actual = optionalDiscipline.get();

        Assertions.assertEquals(excepted, actual);
    }

    @Test
    void findWithSchedulesItemsById() {
        Integer disciplineId = 1;
        Discipline excepted = new Discipline("DN1");

        List<ScheduleItem> exceptedScheduleItems = new ArrayList<>(List.of(
                new ScheduleItem(1),
                new ScheduleItem(7),
                new ScheduleItem(10)
        ));

        Discipline actual = disciplineRepository.findWithSchedulesItemsById(disciplineId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        List<ScheduleItem> actualScheduleItems = actual.getScheduleItems();
        actualScheduleItems.sort(Comparator.comparing(ScheduleItem::getId));

        Assertions.assertEquals(exceptedScheduleItems.size(), actualScheduleItems.size());
        Assertions.assertIterableEquals(exceptedScheduleItems, actualScheduleItems);
    }

    @Test
    void findWithCoursesById() {
        Integer disciplineId = 5;
        Discipline excepted = new Discipline("DN5");

        Set<Course> exceptedCourses = new HashSet<>(Set.of(
                new Course(1),
                new Course(2),
                new Course(3),
                new Course(4),
                new Course(5)
        ));

        Discipline actual = disciplineRepository.findWithCoursesById(disciplineId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        Set<Course> actualCourses = actual.getCourses();

        Assertions.assertEquals(exceptedCourses.size(), actualCourses.size());
        Assertions.assertEquals(exceptedCourses, actualCourses);
    }

    @Test
    void findWithTeachersById() {
        Integer disciplineId = 5;
        Discipline excepted = new Discipline("DN5");

        Set<Teacher> exceptedTeachers = new HashSet<>(Set.of(
                new Teacher(3),
                new Teacher(5)
        ));

        Discipline actual = disciplineRepository.findWithTeachersById(disciplineId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        Set<Teacher> actualTeachers = actual.getTeachers();

        Assertions.assertEquals(exceptedTeachers.size(), actualTeachers.size());
        Assertions.assertEquals(exceptedTeachers, actualTeachers);
    }
}
