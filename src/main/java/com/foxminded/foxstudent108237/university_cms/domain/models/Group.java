package com.foxminded.foxstudent108237.university_cms.domain.models;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.*;

@Entity
@Table(name = "groups")
public class Group implements Comparable<Group> {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "group_id_generator")
    @SequenceGenerator(name = "group_id_generator", sequenceName = "group_id_seq", allocationSize = 1)
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "number")
    private Integer number;

    @Column(name = "group_type")
    @Enumerated(EnumType.STRING)
    private GroupType groupType;

    @ManyToOne
    @JoinColumn(name = "course_id", referencedColumnName = "id")
    private Course course;

    @OneToMany(mappedBy = "group", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<Schedule> schedules = new ArrayList<>();

    @OneToMany(mappedBy = "group")
    private Set<StudentGroupMembership> memberships = new HashSet<>();

    public Group() {
    }

    public Group(Integer id) {
        this.id = id;
    }

    public Group(String name, Integer number) {
        this.name = name;
        this.number = number;
    }

    public void addSchedule(Schedule schedule) {
        schedules.add(schedule);
        schedule.setGroup(this);
    }

    public void removeSchedule(Schedule schedule) {
        schedules.remove(schedule);
        schedule.setGroup(null);
    }

    public void addMembership(StudentGroupMembership membership) {
        memberships.add(membership);
        membership.setGroup(this);
    }

    public void removeMembership(StudentGroupMembership membership) {
        memberships.remove(membership);
        membership.setGroup(null);
    }

    public boolean isMembership(Person person) {
        return memberships.stream().anyMatch(membership -> membership.getStudent().getPerson().equals(person));
    }

    public String getFullName() {
        return name + '-' + number;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public GroupType getGroupType() {
        return groupType;
    }

    public void setGroupType(GroupType groupType) {
        this.groupType = groupType;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public List<Schedule> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<Schedule> schedules) {
        this.schedules = schedules;
    }

    public Set<StudentGroupMembership> getMemberships() {
        return memberships;
    }

    public void setMemberships(Set<StudentGroupMembership> memberships) {
        this.memberships = memberships;
    }

    @Override
    public int compareTo(Group o) {
        int nameComparison = String.CASE_INSENSITIVE_ORDER.compare(name, o.getName());

        if (nameComparison == 0) {
            return number.compareTo(o.getNumber());
        }

        return nameComparison;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;

        Group group = (Group) o;

        return Objects.equals(name, group.getName()) && Objects.equals(number, group.getNumber());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, number);
    }
}
