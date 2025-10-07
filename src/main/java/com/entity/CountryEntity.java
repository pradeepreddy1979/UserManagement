package com.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data

@Entity
@Table(name="country_master")

public class CountryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "country_id")
    private Integer countryId;

    @Column(name = "country_name")
    public String countryName;

}
