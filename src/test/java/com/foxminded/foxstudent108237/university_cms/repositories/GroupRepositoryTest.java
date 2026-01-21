package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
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
class GroupRepositoryTest {

    @Autowired
    private GroupRepository groupRepository;

    @Test
    void findWithSchedulesById() {
        Integer groupId = 1;

        Group excepted = new Group("G1", 1);

        List<Schedule> exceptedSchedules = new ArrayList<>(List.of(
                new Schedule(1),
                new Schedule(2)
        ));

        Group actual = groupRepository.findWithSchedulesById(groupId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        List<Schedule> actualSchedules = actual.getSchedules();

        Assertions.assertEquals(exceptedSchedules.size(), actualSchedules.size());
        Assertions.assertIterableEquals(exceptedSchedules, actualSchedules);
    }

    @Test
    void findWithMembershipsById() {
        Integer groupId = 1;
        Group excepted = new Group("G1", 1);

        Set<StudentGroupMembership> exceptedMemberships = new HashSet<>(Set.of(
                new StudentGroupMembership(1),
                new StudentGroupMembership(3)
        ));

        Group actual = groupRepository.findWithMembershipsById(groupId).orElseThrow();

        Assertions.assertEquals(excepted, actual);

        Set<StudentGroupMembership> actualMemberships = actual.getMemberships();

        Assertions.assertEquals(exceptedMemberships.size(), actualMemberships.size());
        Assertions.assertEquals(exceptedMemberships, actualMemberships);
    }

    @Test
    void findByNameAndNumberAndCourseId() {
        String name = "G1";
        Integer number = 1;
        Integer courseId = 1;

        Group excepted = new Group(name, number);

        Group actual = groupRepository.findByNameAndNumberAndCourseId(name, number, courseId).orElseThrow();

        Assertions.assertEquals(excepted, actual);
    }
}
