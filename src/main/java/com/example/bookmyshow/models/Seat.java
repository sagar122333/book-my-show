package com.example.bookmyshow.models;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity(name = "seats")
public class Seat extends BaseModel {
    private String seatNumber;
    private Integer row;

    @ManyToOne
    private SeatClass seatClass;

    @ManyToOne
    @JoinColumn(name = "screen_id")
    private Screen screen;
}
