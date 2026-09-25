package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.ShowSeatStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"show_id", "seat_id"}),
        indexes = @Index(columnList = "show_id, status"))
public class ShowSeat extends BaseModel {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Show show;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Seat seat;

    @Enumerated(EnumType.STRING)
    private ShowSeatStatus status = ShowSeatStatus.AVAILABLE;

    private Instant blockedTill;

    @ManyToOne(fetch = FetchType.LAZY)
    private User blockedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    private Ticket ticket;

    @Version
    private Long version;

    public boolean isClaimable(Instant now) {
        return status == ShowSeatStatus.AVAILABLE
                || (status == ShowSeatStatus.BLOCKED && blockedTill != null && blockedTill.isBefore(now));
    }
}
