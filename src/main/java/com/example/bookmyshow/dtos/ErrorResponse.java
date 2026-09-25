package com.example.bookmyshow.dtos;

import java.util.List;

public record ErrorResponse(String code, String message, List<Long> unavailableShowSeatIds) {

    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message, List.of());
    }
}
