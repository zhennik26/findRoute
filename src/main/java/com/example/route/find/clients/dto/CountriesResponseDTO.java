package com.example.route.find.clients.dto;

import lombok.Data;

import java.util.List;

@Data
public class CountriesResponseDTO {

    private String cca3;
    private List<String> borders;

}
