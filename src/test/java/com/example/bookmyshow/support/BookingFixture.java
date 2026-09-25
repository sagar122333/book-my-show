package com.example.bookmyshow.support;

import com.example.bookmyshow.models.City;
import com.example.bookmyshow.models.Movie;
import com.example.bookmyshow.models.MovieRelease;
import com.example.bookmyshow.models.Screen;
import com.example.bookmyshow.models.Seat;
import com.example.bookmyshow.models.SeatClass;
import com.example.bookmyshow.models.Show;
import com.example.bookmyshow.models.ShowSeat;
import com.example.bookmyshow.models.Theater;
import com.example.bookmyshow.models.User;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingFixture {

    private static final List<String> DELETE_ORDER = List.of(
            "ShowSeat", "Ticket", "ShowSeatPricing", "Show",
            "Seat", "Screen", "Theater", "City",
            "SeatClass", "MovieRelease", "Movie", "User");

    private final EntityManager entityManager;
    private final TransactionTemplate transactionTemplate;

    public BookingFixture(EntityManager entityManager, PlatformTransactionManager transactionManager) {
        this.entityManager = entityManager;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public void clear() {
        transactionTemplate.executeWithoutResult(status -> {
            for (String entity : DELETE_ORDER) {
                entityManager.createQuery("delete from " + entity).executeUpdate();
            }
        });
    }

    public Seeded showWithAvailableSeats(int seatCount) {
        return transactionTemplate.execute(status -> {
            String unique = UUID.randomUUID().toString();

            City city = new City();
            city.setName("Bangalore");
            city.setState("Karnataka");
            entityManager.persist(city);

            Theater theater = new Theater();
            theater.setName("PVR Forum");
            theater.setCity(city);
            entityManager.persist(theater);

            Screen screen = new Screen();
            screen.setName("Audi 1");
            screen.setTheater(theater);
            entityManager.persist(screen);

            SeatClass seatClass = new SeatClass();
            seatClass.setName("Recliner " + unique);
            seatClass.setDisplayOrder(1);
            entityManager.persist(seatClass);

            Movie movie = new Movie();
            movie.setTitle("Dune");
            entityManager.persist(movie);

            MovieRelease release = new MovieRelease();
            release.setMovie(movie);
            release.setLanguage("English");
            release.setRuntimeMinutes(155);
            entityManager.persist(release);

            Show show = new Show();
            show.setMovieRelease(release);
            show.setScreen(screen);
            show.setStartTime(LocalDateTime.now().plusHours(2));
            show.setEndTime(LocalDateTime.now().plusHours(5));
            entityManager.persist(show);

            List<Long> showSeatIds = new ArrayList<>();
            for (int number = 1; number <= seatCount; number++) {
                Seat seat = new Seat();
                seat.setRowLabel("A");
                seat.setSeatNumber(number);
                seat.setScreen(screen);
                seat.setSeatClass(seatClass);
                entityManager.persist(seat);

                ShowSeat showSeat = new ShowSeat();
                showSeat.setShow(show);
                showSeat.setSeat(seat);
                entityManager.persist(showSeat);
                showSeatIds.add(showSeat.getId());
            }

            User user = new User();
            user.setName("Sagar");
            user.setEmail(unique + "@example.com");
            entityManager.persist(user);

            return new Seeded(user.getId(), show.getId(), List.copyOf(showSeatIds));
        });
    }

    public record Seeded(Long userId, Long showId, List<Long> showSeatIds) {
    }
}
