package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(
        scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class ScheduleRepositoryTest {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Test
    void findWithScheduleItemsById() {
        Integer scheduleId = 1;

        List<ScheduleItem> exceptedScheduleItems = new ArrayList<>(List.of(
                new ScheduleItem(1),
                new ScheduleItem(2),
                new ScheduleItem(3)
        ));

        Schedule excepted = new Schedule(scheduleId);

        Schedule actual = scheduleRepository.findWithScheduleItemsById(scheduleId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        List<ScheduleItem> actualScheduleItems = actual.getScheduleItems();
        actualScheduleItems.sort(Comparator.comparing(ScheduleItem::getId));

        Assertions.assertEquals(exceptedScheduleItems.size(), actualScheduleItems.size());
        Assertions.assertIterableEquals(exceptedScheduleItems, actualScheduleItems);
    }

    @Test
    void findByDateAndGroupId() {
        LocalDate date = LocalDate.of(2000, 1, 1);
        Integer groupId = 1;

        Schedule excepted = new Schedule(1);

        Schedule actual = scheduleRepository.findByDateAndGroupId(date, groupId).orElseThrow();

        Assertions.assertEquals(excepted, actual);
    }
}
