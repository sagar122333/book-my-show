package com.example.bookmyshow.models;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Data;

import java.util.List;

@Data
@Entity(name = "cities")
public class City extends BaseModel {
    private String name;
    private String state;
    @OneToMany(mappedBy = "city")
    private List<Theater> theaters;
}
