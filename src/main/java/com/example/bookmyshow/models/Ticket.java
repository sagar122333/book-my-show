package com.example.bookmyshow.models;


import com.example.bookmyshow.models.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity(name = "tickets")
public class Ticket extends BaseModel{

    @ManyToOne
    private Show show;

    @OneToMany
    List<Seat> seats;

    @ManyToOne
    private User user;

    @Enumerated(EnumType.ORDINAL)
    private TicketStatus status;
}
