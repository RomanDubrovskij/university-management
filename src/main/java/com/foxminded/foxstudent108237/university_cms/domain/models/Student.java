package com.foxminded.foxstudent108237.university_cms.domain.models;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "students")
public class Student {


    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_id_generator")
    @SequenceGenerator(name = "student_id_generator", sequenceName = "student_id_seq", allocationSize = 1)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "person_id", referencedColumnName = "id", unique = true)
    private Person person;

    @OneToMany(mappedBy = "student")
    private Set<StudentGroupMembership> memberships = new HashSet<>();

    public Student() {
    }

    public Student(Integer id) {
        this.id = id;
    }

    public void addMembership(StudentGroupMembership membership) {
        memberships.add(membership);
        membership.setStudent(this);
    }

    public void removeMembership(StudentGroupMembership membership) {
        memberships.remove(membership);
        membership.setStudent(null);
    }

    public Student(Person person) {
        this.person = person;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public Set<StudentGroupMembership> getMemberships() {
        return memberships;
    }

    public void setMemberships(Set<StudentGroupMembership> memberships) {
        this.memberships = memberships;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;

        Student student = (Student) o;

        return id != null && Objects.equals(id, student.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
