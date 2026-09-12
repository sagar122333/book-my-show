package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.Feature;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Entity(name = "shows")
public class Show extends BaseModel {
    @ManyToOne
    private MovieRelease movie;
    private Date startTime;
    private Date endTime;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.ORDINAL)
    private List<Feature> features;

    @OneToMany(mappedBy = "show")
    private List<ShowSeat> seats;

    @ManyToOne
    @JoinColumn(name = "screen_id")
    private Screen screen;
}
