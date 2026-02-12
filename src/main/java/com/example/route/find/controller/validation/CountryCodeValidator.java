package com.example.route.find.controller.validation;

import com.example.route.find.service.CountryCache;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class CountryCodeValidator implements ConstraintValidator<CountryCode, String> {

    private final CountryCache countryCache;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (StringUtils.isBlank(value)) {
            context.buildConstraintViolationWithTemplate(
                    "Country code cannot be null or empty"
            ).addConstraintViolation();
            return false;
        }

        if (!countryCache.exists(value)) {
            context.buildConstraintViolationWithTemplate(
                    "Country with code '" + value + "' not found"
            ).addConstraintViolation();
            return false;
        }

        return true;
    }
}
