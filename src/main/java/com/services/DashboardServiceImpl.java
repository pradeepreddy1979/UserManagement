package com.services;

import com.entity.DTO.QuoteApiResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service

public class DashboardServiceImpl implements DashboardService {

    private String quoteApiURL = "https://dummyjson.com/quotes/random";

    @Override
    public QuoteApiResponseDTO getQuote() {

        RestTemplate rt = new RestTemplate();

        //send HTTP GET req and store Response into QuoteApiResponseDTO object
        ResponseEntity<QuoteApiResponseDTO> forEntity =
                rt.getForEntity(quoteApiURL, QuoteApiResponseDTO.class);

        QuoteApiResponseDTO body = forEntity.getBody();

        return body;
    }
}
