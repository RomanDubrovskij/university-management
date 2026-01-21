package com.foxminded.foxstudent108237.university_cms.domain.models;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "majors")
public class Major {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "major_id_generator")
    @SequenceGenerator(name = "major_id_generator", sequenceName = "major_id_seq", allocationSize = 1)
    private Integer id;

    @Column(name = "name")
    private String name;

    @OneToMany(mappedBy = "major", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<Course> courses = new ArrayList<>();

    public Major() {
    }

    public void addCourse(Course course) {
        courses.add(course);
        course.setMajor(this);
    }

    public void removeCourse(Course course) {
        courses.remove(course);
        course.setMajor(null);
    }

    public Major(Integer id) {
        this.id = id;
    }

    public Major(String name) {
        this.name = name;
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

    public List<Course> getCourses() {
        return courses;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;

        Major major = (Major) o;

        return Objects.equals(name, major.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
