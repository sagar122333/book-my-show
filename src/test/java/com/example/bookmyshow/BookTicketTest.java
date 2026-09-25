package com.example.bookmyshow;

import com.example.bookmyshow.dtos.BookTicketRequest;
import com.example.bookmyshow.models.BaseModel;
import com.example.bookmyshow.models.ShowSeat;
import com.example.bookmyshow.models.Ticket;
import com.example.bookmyshow.models.enums.ShowSeatStatus;
import com.example.bookmyshow.models.enums.TicketStatus;
import com.example.bookmyshow.repositories.ShowSeatRepository;
import com.example.bookmyshow.repositories.TicketRepository;
import com.example.bookmyshow.support.BookingFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(BookingFixture.class)
class BookTicketTest {

    @Autowired
    private BookingFixture fixture;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Value("${local.server.port}")
    private int port;

    private RestClient rest;
    private Long userId;
    private List<Long> showSeatIds;

    @BeforeEach
    void setUp() {
        rest = RestClient.builder().baseUrl("http://localhost:" + port).build();
        fixture.clear();
        BookingFixture.Seeded seeded = fixture.showWithAvailableSeats(3);
        userId = seeded.userId();
        showSeatIds = seeded.showSeatIds();
    }

    @Test
    void booking_available_seats_blocks_them_and_creates_an_unpaid_ticket() {
        ResponseEntity<String> response = book(userId, showSeatIds, null);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        List<Ticket> tickets = ticketRepository.findAll();
        assertEquals(1, tickets.size());

        Ticket ticket = tickets.get(0);
        assertEquals(TicketStatus.UNPAID, ticket.getStatus());
        assertEquals(0L, ticket.getAmountPaidMinor());

        List<ShowSeat> seats = showSeatRepository.findAllById(showSeatIds);
        assertEquals(3, seats.size());
        assertTrue(seats.stream().allMatch(seat -> seat.getStatus() == ShowSeatStatus.BLOCKED));
        assertTrue(seats.stream().allMatch(seat -> seat.getBlockedTill() != null));

        assertEquals(3, showSeatRepository.findAllByTicketId(ticket.getId()).size());
    }

    @Test
    void one_taken_seat_rejects_the_whole_request_and_leaves_the_others_available() {
        Long taken = showSeatIds.get(1);
        assertEquals(HttpStatus.CREATED, book(userId, List.of(taken), null).getStatusCode());

        ResponseEntity<String> response = book(userId, showSeatIds, null);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains(String.valueOf(taken)));

        assertEquals(1, ticketRepository.count());

        List<ShowSeat> untouched = showSeatRepository.findAllById(
                List.of(showSeatIds.get(0), showSeatIds.get(2)));
        assertEquals(2, untouched.size());
        assertTrue(untouched.stream().allMatch(seat -> seat.getStatus() == ShowSeatStatus.AVAILABLE));
        assertTrue(untouched.stream().allMatch(seat -> seat.getBlockedTill() == null));
    }

    @Test
    void an_unknown_show_seat_id_is_rejected_and_books_nothing() {
        ResponseEntity<String> response = book(userId, List.of(showSeatIds.get(0), 999_999L), null);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(0, ticketRepository.count());
        assertEquals(ShowSeatStatus.AVAILABLE,
                showSeatRepository.findById(showSeatIds.get(0)).orElseThrow().getStatus());
    }

    @Test
    void an_unknown_user_is_rejected_and_books_nothing() {
        ResponseEntity<String> response = book(999_999L, showSeatIds, null);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(0, ticketRepository.count());
    }

    @Test
    void the_same_request_id_replayed_returns_the_first_ticket_instead_of_a_second_one() {
        ResponseEntity<String> first = book(userId, showSeatIds, "req-1");
        ResponseEntity<String> second = book(userId, showSeatIds, "req-1");

        assertEquals(HttpStatus.CREATED, first.getStatusCode());
        assertEquals(HttpStatus.CREATED, second.getStatusCode());
        assertEquals(1, ticketRepository.count());
    }

    @Test
    void only_one_of_eight_concurrent_requests_for_the_same_seats_succeeds() throws Exception {
        int threads = 8;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(threads);
        AtomicInteger created = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    if (book(userId, showSeatIds, null).getStatusCode().value() == 201) {
                        created.incrementAndGet();
                    }
                } catch (Exception ignored) {
                } finally {
                    finished.countDown();
                }
            });
        }

        start.countDown();
        assertTrue(finished.await(60, TimeUnit.SECONDS));
        pool.shutdownNow();

        assertEquals(1, created.get());
        assertEquals(1, ticketRepository.count());

        List<ShowSeat> seats = showSeatRepository.findAllById(showSeatIds);
        assertEquals(3, seats.stream().filter(s -> s.getStatus() == ShowSeatStatus.BLOCKED).count());

        Long ticketId = ticketRepository.findAll().get(0).getId();
        List<Long> booked = showSeatRepository.findAllByTicketId(ticketId).stream()
                .map(BaseModel::getId)
                .sorted()
                .toList();
        assertEquals(showSeatIds.stream().sorted().toList(), booked);
    }

    private ResponseEntity<String> book(Long userId, List<Long> seatIds, String requestId) {
        return rest.post()
                .uri("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new BookTicketRequest(userId, seatIds, requestId))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                })
                .toEntity(String.class);
    }
}
