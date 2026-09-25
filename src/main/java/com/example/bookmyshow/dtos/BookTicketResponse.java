package com.example.bookmyshow.dtos;

import com.example.bookmyshow.models.enums.TicketStatus;

import java.util.List;

public record BookTicketResponse(Long ticketId,
                                 Long showId,
                                 TicketStatus status,
                                 List<Long> showSeatIds,
                                 long amountPaidMinor) {
}
