package com.example.bookmyshow.models;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"screen_id", "row_label", "seat_number"}))
public class Seat extends BaseModel {
    private String rowLabel;

    private int seatNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private SeatClass seatClass;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Screen screen;
}
