package com.foxminded.foxstudent108237.university_cms.domain.models;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.*;

@Entity
@Table(name = "disciplines")
public class Discipline implements Comparable<Discipline> {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "discipline_id_generator")
    @SequenceGenerator(name = "discipline_id_generator", sequenceName = "discipline_id_seq", allocationSize = 1)
    private Integer id;

    @Column(name = "name")
    private String name;

    @OneToMany(mappedBy = "discipline", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<ScheduleItem> scheduleItems = new ArrayList<>();

    @ManyToMany(mappedBy = "disciplines")
    private Set<Course> courses = new HashSet<>();

    @ManyToMany(mappedBy = "disciplines")
    private Set<Teacher> teachers = new HashSet<>();

    public Discipline() {
    }

    public Discipline(int id) {
        this.id = id;
    }

    public Discipline(String name) {
        this.name = name;
    }

    public void addScheduleItem(ScheduleItem scheduleItem) {
        scheduleItems.add(scheduleItem);
        scheduleItem.setDiscipline(this);
    }

    public void removeScheduleItem(ScheduleItem scheduleItem) {
        scheduleItems.remove(scheduleItem);
        scheduleItem.setDiscipline(null);
    }

    public void addCourse(Course course) {
        courses.add(course);
        if (Objects.isNull(course.getDisciplines())) {
            course.setDisciplines(new HashSet<>());
        }
        course.getDisciplines().add(this);
    }

    public void removeCourse(Course course) {
        courses.remove(course);
        if (Objects.nonNull(course.getDisciplines())) {
            course.getDisciplines().remove(this);
        }
    }

    public void addTeacher(Teacher teacher) {
        teachers.add(teacher);
        if (Objects.isNull(teacher.getDisciplines())) {
            teacher.setDisciplines(new HashSet<>());
        }
        teacher.getDisciplines().add(this);
    }

    public void removeTeacher(Teacher teacher) {
        teachers.remove(teacher);
        if (Objects.nonNull(teacher.getDisciplines())) {
            teacher.getDisciplines().remove(this);
        }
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

    public List<ScheduleItem> getScheduleItems() {
        return scheduleItems;
    }

    public void setScheduleItems(List<ScheduleItem> scheduleItems) {
        this.scheduleItems = scheduleItems;
    }

    public Set<Course> getCourses() {
        return courses;
    }

    public void setCourses(Set<Course> courses) {
        this.courses = courses;
    }

    public Set<Teacher> getTeachers() {
        return teachers;
    }

    public void setTeachers(Set<Teacher> teachers) {
        this.teachers = teachers;
    }

    @Override
    public int compareTo(Discipline o) {
        return name.compareTo(o.getName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;

        Discipline discipline = (Discipline) o;

        return Objects.equals(name, discipline.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
