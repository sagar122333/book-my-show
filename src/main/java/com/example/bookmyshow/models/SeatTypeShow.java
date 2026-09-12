package com.example.bookmyshow.models;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity(name = "seats_type_show")
public class SeatTypeShow extends BaseModel {
    @ManyToOne
    private Show show;
    @ManyToOne
    private SeatClass seatClass;
    private double price;
}
