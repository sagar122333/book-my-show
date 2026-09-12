package com.example.bookmyshow.models;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

import java.util.List;

@Data
@Entity(name = "theaters")
public class Theater extends BaseModel {
    private String name;
    private String address;

    @OneToMany(mappedBy = "theater")
    private List<Screen> screens;

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;
}
