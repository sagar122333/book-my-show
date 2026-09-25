package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.Feature;
import com.example.bookmyshow.models.enums.ShowStatus;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "shows")
public class Show extends BaseModel {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private MovieRelease movieRelease;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Screen screen;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private ShowStatus status = ShowStatus.SCHEDULED;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    private Set<Feature> features = EnumSet.noneOf(Feature.class);
}
