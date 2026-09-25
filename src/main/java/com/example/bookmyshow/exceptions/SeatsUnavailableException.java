package com.example.bookmyshow.exceptions;

import java.util.List;

public class SeatsUnavailableException extends RuntimeException {

    private final List<Long> unavailableShowSeatIds;

    public SeatsUnavailableException(List<Long> unavailableShowSeatIds) {
        super("Seats no longer available: " + unavailableShowSeatIds);
        this.unavailableShowSeatIds = List.copyOf(unavailableShowSeatIds);
    }

    public List<Long> getUnavailableShowSeatIds() {
        return unavailableShowSeatIds;
    }
}
