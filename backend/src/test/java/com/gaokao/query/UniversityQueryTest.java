package com.gaokao.query;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UniversityQueryTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void defaultPageAndSizeAreValid() {
        UniversityQuery query = new UniversityQuery();
        assertTrue(validator.validate(query).isEmpty());
    }

    @Test
    void pageZeroIsInvalid() {
        UniversityQuery query = new UniversityQuery();
        query.setPage(0);
        Set<ConstraintViolation<UniversityQuery>> violations = validator.validate(query);
        assertFalse(violations.isEmpty());
    }

    @Test
    void sizeOver100IsInvalid() {
        UniversityQuery query = new UniversityQuery();
        query.setSize(101);
        Set<ConstraintViolation<UniversityQuery>> violations = validator.validate(query);
        assertFalse(violations.isEmpty());
    }
}
