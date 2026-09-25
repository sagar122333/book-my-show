package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.Feature;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"movie_id", "language"}))
public class MovieRelease extends BaseModel {
    private String language;

    private int runtimeMinutes;

    private LocalDate releasedOn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Movie movie;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    private Set<Feature> features = EnumSet.noneOf(Feature.class);

    public Duration runtime() {
        return Duration.ofMinutes(runtimeMinutes);
    }
}
