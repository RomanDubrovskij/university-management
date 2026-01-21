package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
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
class ScheduleItemRepositoryTest {

    @Autowired
    private ScheduleItemRepository scheduleItemRepository;

    @Test
    void findByScheduleIdAndOrderItem() {
        Integer scheduleId = 1;
        Integer orderItem = 1;

        ScheduleItem excepted = new ScheduleItem(1);

        ScheduleItem actual = scheduleItemRepository.findByScheduleIdAndOrderItem(scheduleId, orderItem).orElseThrow();

        Assertions.assertEquals(excepted, actual);
    }
}
