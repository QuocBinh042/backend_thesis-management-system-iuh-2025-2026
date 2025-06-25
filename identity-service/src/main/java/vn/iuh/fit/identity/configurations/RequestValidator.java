package vn.iuh.fit.identity.configurations;

import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RequestValidator.java
 * @date 6/4/2025 12:56 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
public class RequestValidator {
    @Inject
    Validator validator;

    public <T> Mono<T> validate(T obj) {

        if (obj == null) {
            return Mono.error(new IllegalArgumentException());
        }

        Set<ConstraintViolation<T>> violations = this.validator.validate(obj);
        if (violations == null || violations.isEmpty()) {
            return Mono.just(obj);
        }

        return Mono.error(new ConstraintViolationException(violations));
    }

    public <T> Mono<List<T>> validateAll(List<T> list) {
        if (list == null || list.isEmpty()) {
            return Mono.error(new IllegalArgumentException("List is empty"));
        }

        List<ConstraintViolationException> violations = list.stream()
                .flatMap(item -> {
                    Set<ConstraintViolation<T>> v = validator.validate(item);
                    if (!v.isEmpty()) {
                        return Stream.of(new ConstraintViolationException(v));
                    }
                    return Stream.empty();
                })
                .toList();

        if (!violations.isEmpty()) {
            Set<ConstraintViolation<?>> allViolations = violations.stream()
                    .flatMap(e -> e.getConstraintViolations().stream())
                    .collect(Collectors.toSet());

            return Mono.error(new ConstraintViolationException(allViolations));
        }

        return Mono.just(list);
    }
}
