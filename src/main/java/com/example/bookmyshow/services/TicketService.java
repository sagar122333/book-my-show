package com.example.bookmyshow.services;

import com.example.bookmyshow.dtos.BookTicketRequest;
import com.example.bookmyshow.dtos.BookTicketResponse;
import com.example.bookmyshow.exceptions.InvalidBookingException;
import com.example.bookmyshow.exceptions.NotFoundException;
import com.example.bookmyshow.exceptions.SeatsUnavailableException;
import com.example.bookmyshow.models.BaseModel;
import com.example.bookmyshow.models.ShowSeat;
import com.example.bookmyshow.models.Ticket;
import com.example.bookmyshow.models.User;
import com.example.bookmyshow.models.enums.ShowSeatStatus;
import com.example.bookmyshow.models.enums.TicketStatus;
import com.example.bookmyshow.repositories.ShowSeatRepository;
import com.example.bookmyshow.repositories.TicketRepository;
import com.example.bookmyshow.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private static final Duration BLOCK_WINDOW = Duration.ofMinutes(10);

    private final UserRepository userRepository;
    private final ShowSeatRepository showSeatRepository;
    private final TicketRepository ticketRepository;

    public TicketService(UserRepository userRepository,
                         ShowSeatRepository showSeatRepository,
                         TicketRepository ticketRepository) {
        this.userRepository = userRepository;
        this.showSeatRepository = showSeatRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public BookTicketResponse bookTicket(BookTicketRequest request) {
        if (request.userId() == null) {
            throw new InvalidBookingException("userId is required");
        }
        if (request.showSeatIds() == null || request.showSeatIds().isEmpty()) {
            throw new InvalidBookingException("At least one showSeatId is required");
        }

        List<Long> requestedIds = request.showSeatIds().stream()
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        if (requestedIds.isEmpty()) {
            throw new InvalidBookingException("At least one showSeatId is required");
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("No user with id " + request.userId()));

        if (request.requestId() != null) {
            Optional<Ticket> replay =
                    ticketRepository.findByUser_IdAndRequestId(user.getId(), request.requestId());
            if (replay.isPresent()) {
                Ticket existing = replay.get();
                return toResponse(existing, showSeatRepository.findAllByTicketId(existing.getId()));
            }
        }

        List<ShowSeat> seats = showSeatRepository.lockAllByIdInOrder(requestedIds);

        if (seats.size() != requestedIds.size()) {
            Set<Long> found = seats.stream().map(BaseModel::getId).collect(Collectors.toSet());
            List<Long> missing = requestedIds.stream().filter(id -> !found.contains(id)).toList();
            throw new NotFoundException("No showSeat with id " + missing);
        }

        Set<Long> showIds = seats.stream()
                .map(seat -> seat.getShow().getId())
                .collect(Collectors.toSet());
        if (showIds.size() > 1) {
            throw new InvalidBookingException("All seats must belong to the same show");
        }

        Instant now = Instant.now();
        List<Long> unavailable = seats.stream()
                .filter(seat -> !seat.isClaimable(now))
                .map(BaseModel::getId)
                .toList();
        if (!unavailable.isEmpty()) {
            throw new SeatsUnavailableException(unavailable);
        }

        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setShow(seats.get(0).getShow());
        ticket.setStatus(TicketStatus.UNPAID);
        ticket.setRequestId(request.requestId());
        ticketRepository.save(ticket);

        Instant blockedTill = now.plus(BLOCK_WINDOW);
        for (ShowSeat seat : seats) {
            seat.setStatus(ShowSeatStatus.BLOCKED);
            seat.setBlockedTill(blockedTill);
            seat.setBlockedBy(user);
            seat.setTicket(ticket);
        }

        return toResponse(ticket, seats);
    }

    private BookTicketResponse toResponse(Ticket ticket, List<ShowSeat> seats) {
        return new BookTicketResponse(
                ticket.getId(),
                ticket.getShow().getId(),
                ticket.getStatus(),
                seats.stream().map(BaseModel::getId).sorted().toList(),
                ticket.getAmountPaidMinor());
    }
}
