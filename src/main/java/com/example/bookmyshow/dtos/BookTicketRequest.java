package com.example.bookmyshow.dtos;

import java.util.List;

public record BookTicketRequest(Long userId, List<Long> showSeatIds, String requestId) {
}
