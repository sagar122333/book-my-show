package com.example.bookmyshow.models;

import jakarta.persistence.Entity;
import lombok.Data;

@Data
@Entity(name = "seats_class")
public class SeatClass extends BaseModel {
    private String seatClass;
}
