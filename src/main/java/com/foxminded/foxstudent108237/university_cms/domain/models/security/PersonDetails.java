package com.foxminded.foxstudent108237.university_cms.domain.models.security;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public record PersonDetails(Person person) implements UserDetails {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return person.getAuthorities().stream()
                .map(authority -> new SimpleGrantedAuthority(authority.getValue()))
                .toList();
    }

    @Override
    public String getPassword() {
        return person.getPassword();
    }

    @Override
    public String getUsername() {
        return person.getUsername();
    }
}
