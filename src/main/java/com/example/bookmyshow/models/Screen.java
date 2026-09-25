package com.example.bookmyshow.models;

import com.example.bookmyshow.models.enums.Feature;
import com.example.bookmyshow.models.enums.ScreenStatus;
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

import java.util.EnumSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"theater_id", "name"}))
public class Screen extends BaseModel {
    private String name;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    private Set<Feature> features = EnumSet.noneOf(Feature.class);

    @Enumerated(EnumType.STRING)
    private ScreenStatus status = ScreenStatus.OPERATIONAL;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Theater theater;
}
