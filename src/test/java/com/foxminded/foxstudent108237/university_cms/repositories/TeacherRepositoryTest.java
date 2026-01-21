package com.foxminded.foxstudent108237.university_cms.repositories;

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
class TeacherRepositoryTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Test
    void findWithDisciplinesById() {
        Integer teacherId = 1;

        Set<Discipline> exceptedDisciplines = new HashSet<>(Set.of(
                new Discipline("DN2"),
                new Discipline("DN6")
        ));

        Teacher excepted = new Teacher(teacherId);

        Teacher actual = teacherRepository.findWithDisciplinesById(teacherId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        Set<Discipline> actualDisciplines = actual.getDisciplines();

        Assertions.assertEquals(exceptedDisciplines.size(), actualDisciplines.size());
        Assertions.assertIterableEquals(exceptedDisciplines, actualDisciplines);
    }

    @Test
    void findWithScheduleItemsById() {
        Integer teacherId = 1;

        List<ScheduleItem> exceptedScheduleItems = new ArrayList<>(List.of(
                new ScheduleItem(5),
                new ScheduleItem(9)
        ));

        Teacher excepted = new Teacher(teacherId);

        Teacher actual = teacherRepository.findWithScheduleItemsById(teacherId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        List<ScheduleItem> actualScheduleItems = actual.getScheduleItems();
        actualScheduleItems.sort(Comparator.comparing(ScheduleItem::getId));

        Assertions.assertEquals(exceptedScheduleItems.size(), actualScheduleItems.size());
        Assertions.assertIterableEquals(exceptedScheduleItems, actualScheduleItems);
    }

    @Test
    void findByPersonUsername() {
        String username = "UN7";

        Teacher excepted = new Teacher(2);

        Teacher actual = teacherRepository.findByPersonUsername(username).orElseThrow();

        Assertions.assertEquals(excepted, actual);
    }
}
