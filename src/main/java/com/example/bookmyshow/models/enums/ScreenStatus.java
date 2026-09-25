package com.example.bookmyshow.models.enums;

public enum ScreenStatus {
    OPERATIONAL,
    UNDER_MAINTENANCE,
    CLOSED;

    public boolean canHostShows() {
        return this == OPERATIONAL;
    }
}
