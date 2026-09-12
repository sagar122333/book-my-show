package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.Feature;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity(name = "movies")
public class Movie extends BaseModel {

    private String title;
    private String description;
    private String originalLanguage;
    private Integer releaseYear;

    @OneToMany(mappedBy = "movie")
    private List<MovieRelease> movieReleases;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.ORDINAL)
    private List<Feature> features;
}
