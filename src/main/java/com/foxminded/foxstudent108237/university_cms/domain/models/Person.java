package com.foxminded.foxstudent108237.university_cms.domain.models;

import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import jakarta.persistence.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.BatchSize;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "people")
public class Person {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "person_id_generator")
    @SequenceGenerator(name = "person_id_generator", sequenceName = "person_id_seq", allocationSize = 1)
    private Integer id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "age")
    private Integer age;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    @Column(name = "email")
    private String email;

    @ElementCollection(targetClass = Authority.class)
    @CollectionTable(name = "people_authorities",
            joinColumns = @JoinColumn(name = "person_id"))
    @Column(name = "authority_name", nullable = false)
    @Enumerated(EnumType.STRING)
    @BatchSize(size = 20)
    private Set<Authority> authorities = new HashSet<>();

    @OneToOne(mappedBy = "person", orphanRemoval = true, cascade = CascadeType.ALL)
    private Student student;

    @OneToOne(mappedBy = "person", orphanRemoval = true, cascade = CascadeType.ALL)
    private Teacher teacher;

    public Person() {
    }

    public Person(int id) {
        this.id = id;
    }

    public Person(String username) {
        this.username = username;
    }

    public Person(String username, String email) {
        this.username = username;
        this.email = email;
    }

    public void addAuthority(Authority authority) {
        authorities.add(authority);
    }

    public void removeAuthority(Authority authority) {
        authorities.remove(authority);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Authority> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(Set<Authority> authorities) {
        this.authorities = authorities;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public String getAuthoritiesAsString() {
        if (authorities.isEmpty()) {
            return "";
        } else {
            return this.authorities.stream()
                    .map(Authority::getValue)
                    .collect(Collectors.joining(", "));
        }
    }

    public boolean hasAuthority(String s) {
        return authorities.contains(Authority.valueOf(s));
    }

    public boolean hasAnyAuthority(String... authorities) {
        return Arrays.stream(authorities).anyMatch(this::hasAuthority);
    }

    public boolean hasNoAuthority(String s) {
        return !hasAuthority(s);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;

        Person person = (Person) o;

        return Objects.equals(username, person.getUsername());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(username);
    }
}
