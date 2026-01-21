package com.foxminded.foxstudent108237.university_cms.domain.models;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "course_id_generator")
    @SequenceGenerator(name = "course_id_generator", sequenceName = "course_id_seq", allocationSize = 1)
    private Integer id;

    @Column(name = "year_of_study")
    private Integer yearOfStudy;

    @Column(name = "academic_year")
    private Integer academicYear;

    @ManyToOne
    @JoinColumn(name = "major_id", referencedColumnName = "id")
    private Major major;

    @OneToMany(mappedBy = "course", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<Group> groups = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinTable(name = "courses_disciplines",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "discipline_id"))
    private Set<Discipline> disciplines = new HashSet<>();

    public Course() {
    }

    public Course(Integer id) {
        this.id = id;
    }

    public Course(int yearOfStudy, int academicYear, Major major) {
        this.yearOfStudy = yearOfStudy;
        this.academicYear = academicYear;
        this.major = major;
    }

    public void addGroup(Group group) {
        groups.add(group);
        group.setCourse(this);
    }

    public void removeGroup(Group group) {
        groups.remove(group);
        group.setCourse(null);
    }

    public void addDiscipline(Discipline discipline) {
        disciplines.add(discipline);
        if (Objects.isNull(discipline.getCourses())) {
            discipline.setCourses(new HashSet<>());
        }
        discipline.getCourses().add(this);
    }

    public void removeDiscipline(Discipline discipline) {
        disciplines.remove(discipline);
        if (Objects.nonNull(discipline.getCourses())) {
            discipline.getCourses().remove(this);
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(Integer yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public Integer getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(Integer academicYear) {
        this.academicYear = academicYear;
    }

    public Major getMajor() {
        return major;
    }

    public void setMajor(Major major) {
        this.major = major;
    }

    public List<Group> getGroups() {
        return groups;
    }

    public void setGroups(List<Group> groups) {
        this.groups = groups;
    }

    public Set<Discipline> getDisciplines() {
        return disciplines;
    }

    public void setDisciplines(Set<Discipline> disciplines) {
        this.disciplines = disciplines;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;

        Course course = (Course) o;

        return id != null && Objects.equals(id, course.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
