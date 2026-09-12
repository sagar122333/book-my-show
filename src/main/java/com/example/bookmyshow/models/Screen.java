package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.Feature;
import com.example.bookmyshow.models.enums.ScreenStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity(name = "screens")
public class Screen extends BaseModel {
    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(value = EnumType.ORDINAL)
    private List<Feature> features;

    @Enumerated(EnumType.ORDINAL)
    private ScreenStatus status;

    @OneToMany(mappedBy = "screen")
    private List<Seat> seats;

    @ManyToOne
    @JoinColumn(name = "theater_id")
    private Theater theater;
}
