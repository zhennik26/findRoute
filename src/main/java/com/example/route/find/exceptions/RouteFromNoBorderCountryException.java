package com.example.route.find.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class RouteFromNoBorderCountryException extends RuntimeException {
    public RouteFromNoBorderCountryException(String message) {
        super(message);
    }
}
