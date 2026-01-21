package com.foxminded.foxstudent108237.university_cms.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import org.springframework.http.HttpMethod;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.Map;

public final class TestUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule())
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    private TestUtils() {

    }

    public static <T> MockHttpServletRequestBuilder postForm(T dto, String urlTemplate, Object... uriVars) {
        return form(dto, HttpMethod.POST, urlTemplate, uriVars);
    }

    public static <T> MockHttpServletRequestBuilder patchForm(T dto, String urlTemplate, Object... uriVars) {
        return form(dto, HttpMethod.PATCH, urlTemplate, uriVars);
    }

    private static <T> MockHttpServletRequestBuilder form(T dto, HttpMethod method, String urlTemplate, Object... uriVars) {
        Map<String, Object> params = objectMapper.convertValue(dto, new TypeReference<>() {
        });

        String uri = UriComponentsBuilder.fromUriString(urlTemplate).buildAndExpand(uriVars).encode().toUriString();
        MockHttpServletRequestBuilder builder = MockMvcRequestBuilders.request(method, uri);

        params.forEach((key, value) -> {
            if (value != null) {
                builder.param(key, value.toString());
            }
        });

        return builder.with(SecurityMockMvcRequestPostProcessors.csrf());
    }

    public static PersonDetails personDetails(Person person, Authority... authorities) {
        Arrays.stream(authorities).forEach(person::addAuthority);
        return new PersonDetails(person);
    }
}
