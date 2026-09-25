package com.example.bookmyshow.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class Movie extends BaseModel {
    private String title;

    @Column(length = 2000)
    private String description;

    private String originalLanguage;

    private Integer releaseYear;

    @OneToMany(mappedBy = "movie")
    private List<MovieRelease> releases = new ArrayList<>();
}
