package com.shrine.form;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

class ReservationFormValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private ReservationForm validForm() {
        ReservationForm form = new ReservationForm();
        form.setName("山田太郎");
        form.setKana("やまだたろう");
        form.setBirthday(LocalDate.of(1990, 1, 1));
        form.setGender("男性");
        form.setPhone("090-9999-9999");
        form.setPostalCode("811-3221");
        form.setAddress("福岡県福津市");
        form.setEmail("taro@example.com");
        form.setPrayerType("厄除け");
        return form;
    }

    private boolean hasViolationOn(ReservationForm form, String field) {
        Set<ConstraintViolation<ReservationForm>> violations = validator.validate(form);
        return violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals(field));
    }

    @Test
    void validFormHasNoViolations() {
        assertTrue(validator.validate(validForm()).isEmpty());
    }

    @Test
    void futureBirthdayIsRejected() {
        ReservationForm form = validForm();
        form.setBirthday(LocalDate.now().plusDays(1));
        assertTrue(hasViolationOn(form, "birthday"));
    }

    @Test
    void phoneWithLettersIsRejected() {
        ReservationForm form = validForm();
        form.setPhone("090-abcd-9999");
        assertTrue(hasViolationOn(form, "phone"));
    }

    @Test
    void postalCodeWithoutSevenDigitsIsRejected() {
        ReservationForm form = validForm();
        form.setPostalCode("811-322");
        assertTrue(hasViolationOn(form, "postalCode"));
    }

    @Test
    void postalCodeWithoutHyphenIsAccepted() {
        ReservationForm form = validForm();
        form.setPostalCode("8113221");
        assertTrue(validator.validate(form).isEmpty());
    }
}
