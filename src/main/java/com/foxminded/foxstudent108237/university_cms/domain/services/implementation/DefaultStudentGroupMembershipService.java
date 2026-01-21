package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.MembershipMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.GroupService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MembershipNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.StudentNotFoundException;
import com.foxminded.foxstudent108237.university_cms.repositories.StudentGroupMembershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DefaultStudentGroupMembershipService implements StudentGroupMembershipService {

    private final StudentGroupMembershipRepository membershipRepository;
    private final StudentService studentService;
    private final GroupService groupService;
    private final MembershipMapper membershipMapper;


    @Autowired
    public DefaultStudentGroupMembershipService(StudentGroupMembershipRepository membershipRepository,
                                                StudentService studentService, GroupService groupService,
                                                MembershipMapper membershipMapper) {
        this.membershipRepository = membershipRepository;
        this.studentService = studentService;
        this.groupService = groupService;
        this.membershipMapper = membershipMapper;
    }

    @Override
    public Page<StudentGroupMembership> findAll(Specification<StudentGroupMembership> specification, Pageable pageable) {
        return membershipRepository.findAll(specification, pageable);
    }

    @Override
    public Optional<StudentGroupMembership> findById(Integer id) {
        return membershipRepository.findById(id);
    }

    @Override
    public StudentGroupMembership getById(Integer id) throws EntityNotFoundException {
        return membershipRepository.findById(id).orElseThrow(() -> new MembershipNotFoundException(id));
    }

    @Override
    @Transactional
    public StudentGroupMembership save(StudentGroupMembership membership) {
        return membershipRepository.save(membership);
    }

    @Override
    @Transactional
    public void saveAll(Collection<StudentGroupMembership> memberships) {
        membershipRepository.saveAll(memberships);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        StudentGroupMembership membership = getById(id);

        membership.getGroup().removeMembership(membership);
        membership.getStudent().removeMembership(membership);

        membershipRepository.deleteById(id);
    }

    @Override
    @Transactional
    public StudentGroupMembership createNewMembership(MembershipCreateDto membershipCreateDto) {
        Student student = studentService.findWithMembershipsByPersonUsername(membershipCreateDto.studentUsername())
                .orElseThrow(()-> new StudentNotFoundException(membershipCreateDto.studentUsername()));
        Group group = groupService.findWithMembershipsById(membershipCreateDto.groupId())
                .orElseThrow(() -> new GroupNotFoundException(membershipCreateDto.groupId()));

        StudentGroupMembership membership = membershipMapper.toMembership(membershipCreateDto);

        membership.setEnrollmentDate(LocalDateTime.now());

        student.addMembership(membership);
        group.addMembership(membership);

        return membershipRepository.save(membership);
    }

    @Override
    @Transactional
    public StudentGroupMembership update(Integer id, MembershipEditDto membershipEditDto) {
        StudentGroupMembership membershipToUpdate = getById(id);

        membershipMapper.updateFromDto(membershipEditDto, membershipToUpdate);

        return membershipToUpdate;
    }

    @Override
    public Optional<StudentGroupMembership> findByStudentPersonUsernameAndGroupId(String studentUsername, Integer groupId) {
        return membershipRepository.findByStudentPersonUsernameAndGroupId(studentUsername, groupId);
    }

    @Override
    public boolean isStudentInGroup(Integer studentId, Integer groupId) {
        return membershipRepository.existsStudentGroupMembershipByStudentIdAndGroupId(studentId, groupId);
    }
}
