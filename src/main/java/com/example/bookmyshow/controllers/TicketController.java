package com.example.bookmyshow.controllers;

import com.example.bookmyshow.dtos.BookTicketRequest;
import com.example.bookmyshow.dtos.BookTicketResponse;
import com.example.bookmyshow.services.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<BookTicketResponse> book(@RequestBody BookTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.bookTicket(request));
    }
}
