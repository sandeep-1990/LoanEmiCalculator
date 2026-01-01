package com.emi.loan.utility;

import com.emi.loan.exception.ValidationException;

import java.util.function.Consumer;

public class Validator {

    public static <T> void validate(T value, Consumer<T> rule, String message) {
        try {
            rule.accept(value);
        } catch (Exception e) {
            throw new ValidationException(message);
        }
    }
}
