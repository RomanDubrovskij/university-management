package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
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
class StudentGroupMembershipRepositoryTest {

    @Autowired
    private StudentGroupMembershipRepository membershipRepository;

    @Test
    void findByStudentPersonUsernameAndGroupId() {
        String username = "UN1";
        Integer groupId = 1;

        StudentGroupMembership excepted = new StudentGroupMembership(1);

        StudentGroupMembership actual = membershipRepository.findByStudentPersonUsernameAndGroupId(username, groupId).orElseThrow();

        Assertions.assertEquals(excepted, actual);
    }

    @Test
    void existsStudentGroupMembershipByStudentIdAndGroupId() {
        Integer studentId = 1;
        Integer groupId = 1;

        boolean actual = membershipRepository.existsStudentGroupMembershipByStudentIdAndGroupId(studentId, groupId);

        Assertions.assertTrue(actual);
    }
}
