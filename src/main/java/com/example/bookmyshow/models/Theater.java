package com.example.bookmyshow.models;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class Theater extends BaseModel {
    private String name;

    private String address;

    private String zoneId = "Asia/Kolkata";

    @OneToMany(mappedBy = "theater")
    private List<Screen> screens = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private City city;
}
