package com.foxminded.foxstudent108237.university_cms.config;

import com.foxminded.foxstudent108237.university_cms.domain.services.security.PersonDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class UniversityCmsConfig {

    private final PersonDetailsService personDetailsService;

    @Autowired
    public UniversityCmsConfig(PersonDetailsService personDetailsService) {
        this.personDetailsService = personDetailsService;
    }

    @Bean
    public SecurityFilterChain config(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity.authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(authorizationManagerRequestMatcherRegistry ->
                        authorizationManagerRequestMatcherRegistry
                                .requestMatchers("/css/**", "/js/**", "/webjars/**", "/images/**", "/error/**")
                                .permitAll()
                                .requestMatchers("/", "/auth/login", "/auth/registration")
                                .permitAll()
                                .requestMatchers(HttpMethod.GET, "/people/new", "/people/{id}/edit",
                                        "/students/new", "/teachers/new",
                                        "/courses/new", "/courses/{id}/edit", "/disciplines/new",
                                        "/disciplines/{id}/edit", "/majors/new", "/majors/{id}/edit",
                                        "/groups/new", "/groups/{id}/edit", "/memberships/{id}/edit",
                                        "/courses/{id}/add-discipline", "/groups/{id}/enroll",
                                        "/teachers/{id}/add-discipline", "/teachers/{id}/remove-discipline",
                                        "/courses/{id}/remove-discipline", "/people/{id}/assignAdmin", "/people/{id}/unassignAdmin",
                                        "/people/{id}/assignStuff", "/people/{id}/unassignStuff")
                                .hasAuthority("ADMIN")
                                .requestMatchers(HttpMethod.POST, "/people", "/students", "/teachers",
                                        "/courses", "/disciplines", "/majors", "/groups", "/memberships",
                                        "/courses/add-discipline", "/courses/remove-discipline",
                                        "/teachers/add-discipline", "/teachers/remove-discipline")
                                .hasAuthority("ADMIN")
                                .requestMatchers(HttpMethod.PATCH, "/people/{id}", "/people/{id}/assignAdmin",
                                        "/people/{id}/unassignAdmin", "/people/{id}/assignStuff",
                                        "/people/{id}/unassignStuff", "/courses/{id}", "/disciplines/{id}",
                                        "/groups/{id}", "/majors/{id}", "/memberships/{id}")
                                .hasAuthority("ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/people/{id}", "/students/{id}", "/groups/{id}",
                                        "/teachers/{id}", "/courses/{id}", "/disciplines/{id}",
                                        "/majors/{id}", "/memberships/{id}")
                                .hasAuthority("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/courses", "/courses/{id}",
                                        "/courses/{id}/groups", "/courses/{id}/disciplines",
                                        "/disciplines", "/disciplines/{id}", "/disciplines/{id}/courses",
                                        "/disciplines/{id}/teachers",
                                        "/majors", "/majors/{id}", "/majors/{id}/courses",
                                        "/people", "/students", "/teachers",
                                        "/schedules", "/schedules/new", "/schedules/{id}/edit",
                                        "/scheduleItems/{id}", "/schedules/{id}/new", "/scheduleItems/{id}/edit")
                                .hasAnyAuthority("STUFF", "ADMIN")
                                .requestMatchers(HttpMethod.POST, "/schedules", "/scheduleItems")
                                .hasAnyAuthority("STUFF", "ADMIN")
                                .requestMatchers(HttpMethod.PATCH, "/schedules/{id}", "/scheduleItems/{id}")
                                .hasAnyAuthority("STUFF", "ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/schedules/{id}", "/scheduleItems/{id}")
                                .hasAnyAuthority("STUFF", "ADMIN")
                                .requestMatchers(HttpMethod.GET, "/students/{id}", "/students/{id}/groups",
                                        "/memberships/{id}", "/student/groups")
                                .hasAnyAuthority("STUDENT", "STUFF", "ADMIN")
                                .requestMatchers(HttpMethod.GET, "/teachers/{id}", "/teachers/{id}/disciplines",
                                        "/teachers/{id}/schedules", "/groups", "/teacher/schedules", "/teacher/disciplines")
                                .hasAnyAuthority("TEACHER", "STUFF", "ADMIN")
                                .requestMatchers(HttpMethod.GET, "/groups/{id}", "/groups/{id}/students",
                                        "/groups/{id}/schedules", "/schedules/{id}", "/schedules/{id}/scheduleItems")
                                .hasAnyAuthority("STUDENT", "TEACHER", "STUFF", "ADMIN")
                                .requestMatchers(HttpMethod.GET, "/profile", "/people/{id}")
                                .hasAnyAuthority("USER", "ADMIN", "STUFF")
                                .anyRequest().authenticated())
                .formLogin(httpSecurityFormLoginConfigurer ->
                        httpSecurityFormLoginConfigurer.loginPage("/auth/login")
                                .loginProcessingUrl("/auth/login")
                                .defaultSuccessUrl("/", true)
                                .failureUrl("/auth/login?error"))
                .logout(httpSecurityLogoutConfigurer -> httpSecurityLogoutConfigurer.logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/"))
                .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(personDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
