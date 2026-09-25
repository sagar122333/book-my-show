package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.TicketStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "request_id"}))
public class Ticket extends BaseModel {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Show show;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @OneToMany(mappedBy = "ticket")
    private List<ShowSeat> showSeats = new ArrayList<>();

    private long amountPaidMinor;

    @Enumerated(EnumType.STRING)
    private TicketStatus status = TicketStatus.UNPAID;

    private String requestId;

    private Instant confirmedAt;
}
