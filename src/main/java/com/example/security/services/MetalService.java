package com.example.security.services;

import com.example.security.configs.AppConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class MetalService {

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    AppConfig appConfig;

    public Map<String, Object> getPrice(){
        String url = String.format("%s/latest?access_key=%s&base=%s&symbols=%s",
                appConfig.getBaseUrl(), appConfig.getApiKey(),
                appConfig.getBase(), appConfig.getSymbol());

        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
        return response.getBody();
    }
}

//    @Scheduled(fixedRate = 60000)
//    public void scheduledPrice(){
//        getPrice();
//    }