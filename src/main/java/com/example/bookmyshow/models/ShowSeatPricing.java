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
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"show_id", "seat_class_id"}))
public class ShowSeatPricing extends BaseModel {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Show show;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private SeatClass seatClass;

    private long priceMinor;
}
