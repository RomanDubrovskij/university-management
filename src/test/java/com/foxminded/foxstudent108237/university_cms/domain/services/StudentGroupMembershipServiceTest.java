package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.MembershipMapper;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.MembershipMapperImpl;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MembershipNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.StudentNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultStudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.repositories.StudentGroupMembershipRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.Optional;

@SpringBootTest(classes = DefaultStudentGroupMembershipService.class)
@Import(MembershipMapperImpl.class)
class StudentGroupMembershipServiceTest {

    @Autowired
    private StudentGroupMembershipService membershipService;

    @MockitoBean
    StudentGroupMembershipRepository membershipRepository;
    @MockitoBean
    StudentService studentService;
    @MockitoBean
    GroupService groupService;
    @MockitoSpyBean
    MembershipMapper membershipMapper;

    private Integer id;
    private String studentUsername;
    private Integer groupId;
    private MembershipRole membershipRole;
    private Integer studentId;
    private String groupName;
    private Integer groupNumber;

    @BeforeEach
    void setUp() {
        id = 1;
        studentUsername = "UN1";
        groupId = 1;
        membershipRole = MembershipRole.ACTIVE;
        studentId = 1;
        groupName = "G1";
        groupNumber = 1;
    }

    @Test
    void createNewMembership_ifStudentUsernameAndGroupIdInDtoIsCorrect_shouldCreate() {
        MembershipCreateDto dto = new MembershipCreateDto(groupId, studentUsername, membershipRole);

        Person person = new Person(studentUsername);

        Student student = new Student(person);
        student.setId(studentId);

        Group group = new Group(groupName, groupNumber);
        group.setId(groupId);

        Mockito.when(studentService.findWithMembershipsByPersonUsername(studentUsername)).thenReturn(Optional.of(student));
        Mockito.when(groupService.findWithMembershipsById(groupId)).thenReturn(Optional.of(group));
        Mockito.when(membershipRepository.save(Mockito.any(StudentGroupMembership.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        StudentGroupMembership actual = membershipService.createNewMembership(dto);

        Assertions.assertNotNull(actual.getEnrollmentDate());
        Assertions.assertEquals(dto.membershipRole(), actual.getMembershipRole());

        Student actualStudent = actual.getStudent();
        Group actualGroup = actual.getGroup();

        Assertions.assertEquals(dto.studentUsername(), actualStudent.getPerson().getUsername());
        Assertions.assertEquals(dto.groupId(), actualGroup.getId());
        Assertions.assertTrue(group.getMemberships().contains(actual));
        Assertions.assertTrue(student.getMemberships().contains(actual));

        Mockito.verify(studentService, Mockito.times(1)).findWithMembershipsByPersonUsername(studentUsername);
        Mockito.verify(groupService, Mockito.times(1)).findWithMembershipsById(groupId);
        Mockito.verify(membershipMapper, Mockito.times(1)).toMembership(dto);
        Mockito.verify(membershipRepository, Mockito.times(1)).save(Mockito.any(StudentGroupMembership.class));
    }

    @Test
    void createNewMembership_ifStudentUsernameInDtoIsIncorrect_shouldThrowStudentNotFoundException() {
        MembershipCreateDto dto = new MembershipCreateDto(null, studentUsername, null);

        Mockito.when(studentService.findWithMembershipsByPersonUsername(studentUsername)).thenReturn(Optional.empty());

        Assertions.assertThrows(StudentNotFoundException.class, () -> membershipService.createNewMembership(dto));

        Mockito.verify(studentService, Mockito.times(1)).findWithMembershipsByPersonUsername(studentUsername);
    }

    @Test
    void createNewMembership_ifGroupIdInDtoIsIncorrect_shouldThrowGroupNotFoundException() {
        MembershipCreateDto dto = new MembershipCreateDto(groupId, studentUsername, null);

        Mockito.when(studentService.findWithMembershipsByPersonUsername(studentUsername)).thenReturn(Optional.of(new Student()));
        Mockito.when(groupService.findWithMembershipsById(groupId)).thenReturn(Optional.empty());

        Assertions.assertThrows(GroupNotFoundException.class, () -> membershipService.createNewMembership(dto));

        Mockito.verify(studentService, Mockito.times(1)).findWithMembershipsByPersonUsername(studentUsername);
        Mockito.verify(groupService, Mockito.times(1)).findWithMembershipsById(groupId);
    }

    @Test
    void update_ifIdAndDtoIsCorrect_shouldUpdate() {
        Person person = new Person(studentUsername);

        MembershipEditDto dto = new MembershipEditDto(id, membershipRole);

        Student student = new Student(person);
        student.setId(studentId);

        Group group = new Group(groupName, groupNumber);

        StudentGroupMembership membershipToUpdate = new StudentGroupMembership(id);
        student.addMembership(membershipToUpdate);
        group.addMembership(membershipToUpdate);
        membershipToUpdate.setMembershipRole(MembershipRole.ACTIVE);

        Mockito.when(membershipRepository.findById(id)).thenReturn(Optional.of(membershipToUpdate));

        StudentGroupMembership actual = membershipService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.membershipRole(), actual.getMembershipRole());
        Assertions.assertTrue(student.getMemberships().contains(actual));
        Assertions.assertTrue(group.getMemberships().contains(actual));

        Mockito.verify(membershipRepository, Mockito.times(1)).findById(id);
        Mockito.verify(membershipMapper, Mockito.times(1)).updateFromDto(dto, membershipToUpdate);
    }

    @Test
    void update_ifIdIncorrect_shouldThrowMembershipNotFoundException() {
        MembershipEditDto dto = new MembershipEditDto(id, null);

        Mockito.when(membershipRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(MembershipNotFoundException.class, () -> membershipService.update(id, dto));

        Mockito.verify(membershipRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void findByStudentPersonUsernameAndGroupId_ifStudentUsernameAndGroupIdIsCorrect_shouldReturnMembership() {
        StudentGroupMembership expected = new StudentGroupMembership(id);

        Mockito.when(membershipRepository.findByStudentPersonUsernameAndGroupId(studentUsername, groupId)).thenReturn(Optional.of(expected));

        StudentGroupMembership actual = membershipService.findByStudentPersonUsernameAndGroupId(studentUsername, groupId).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(membershipRepository, Mockito.times(1)).findByStudentPersonUsernameAndGroupId(studentUsername, groupId);
    }

    @Test
    void findByStudentPersonUsernameAndGroupId_ifStudentUsernameAndGroupIdIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(membershipRepository.findByStudentPersonUsernameAndGroupId(studentUsername, groupId)).thenReturn(Optional.empty());

        Optional<StudentGroupMembership> actual = membershipService.findByStudentPersonUsernameAndGroupId(studentUsername, groupId);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(membershipRepository, Mockito.times(1)).findByStudentPersonUsernameAndGroupId(studentUsername, groupId);
    }

    @Test
    void isStudentInGroup_ifMembershipByStudentIdAndGroupIdExist_shouldReturnTrue() {
        Mockito.when(membershipRepository.existsStudentGroupMembershipByStudentIdAndGroupId(studentId, groupId)).thenReturn(true);

        boolean actual = membershipService.isStudentInGroup(studentId, groupId);

        Assertions.assertTrue(actual);

        Mockito.verify(membershipRepository, Mockito.times(1)).existsStudentGroupMembershipByStudentIdAndGroupId(studentId, groupId);
    }

    @Test
    void isStudentInGroup_ifMembershipByStudentIdAndGroupIdDoesNotExist_shouldReturnFalse() {
        Mockito.when(membershipRepository.existsStudentGroupMembershipByStudentIdAndGroupId(studentId, groupId)).thenReturn(false);

        boolean actual = membershipService.isStudentInGroup(studentId, groupId);

        Assertions.assertFalse(actual);

        Mockito.verify(membershipRepository, Mockito.times(1)).existsStudentGroupMembershipByStudentIdAndGroupId(studentId, groupId);
    }
}
