package com.foxminded.foxstudent108237.university_cms.repositories.specifications.util;

import jakarta.persistence.metamodel.SetAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public abstract class SpecificationBuilder {

    private SpecificationBuilder() {

    }

    public static <T, V> Specification<T> equal(SingularAttribute<T, V> attribute, V value) {
        return ((root, query, criteriaBuilder) -> {
            if (value != null) {
                return criteriaBuilder.equal(root.get(attribute), value);
            } else {
                return null;
            }
        });
    }

    public static <T> Specification<T> like(SingularAttribute<T, String> attribute, String value) {
        return ((root, query, criteriaBuilder) -> {
            if (StringUtils.hasText(value)) {
                return criteriaBuilder.like(criteriaBuilder.lower(root.get(attribute)), "%" + value.toLowerCase() + "%");
            } else {
                return null;
            }
        });
    }

    public static <T, V extends Comparable<? super V>> Specification<T> between(
            SingularAttribute<T, V> attribute, V start, V end) {
        return (root, query, criteriaBuilder) -> {
            if (start != null || end != null) {
                return criteriaBuilder.between(root.get(attribute), start, end);
            } else {
                return null;
            }
        };
    }

    public static <T, V extends Comparable<? super V>> Specification<T> greaterThanOrEqualTo(
            SingularAttribute<T, V> attribute, V value) {
        return (root, query, criteriaBuilder) -> {
            if (value != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get(attribute), value);
            } else {
                return null;
            }
        };
    }

    public static <T, V extends Comparable<? super V>> Specification<T> lessThanOrEqualTo(
            SingularAttribute<T, V> attribute, V value) {
        return (root, query, criteriaBuilder) -> {
            if (value != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get(attribute), value);
            } else {
                return null;
            }
        };
    }

    public static <A, F, V> Specification<A> associationEqual(SingularAttribute<A, F> association, SingularAttribute<F, V> field, V value) {
        return ((root, query, criteriaBuilder) -> {
            if (value != null) {
                return criteriaBuilder.equal(root.join(association).get(field), value);
            } else {
                return null;
            }
        });
    }

    public static <A, F, V> Specification<A> associationEqual(SetAttribute<A, F> association, SingularAttribute<F, V> field, V value) {
        return ((root, query, criteriaBuilder) -> {
            if (value != null) {
                return criteriaBuilder.equal(root.join(association).get(field), value);
            } else {
                return null;
            }
        });
    }
}
