package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.Feature;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Entity(name = "movie_releases")
public class MovieRelease extends BaseModel {
    private String language;
    private Integer runTime;
    private Date releasedOn;

    @ManyToOne
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.ORDINAL)
    private List<Feature> features;
}
