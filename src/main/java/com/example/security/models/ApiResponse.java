package com.example.security.models;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
public class ApiResponse {
    String status;
    Object data;
    String timeStamp;

    public ApiResponse(String status, Object data){
        this.status = status;
        this.data = data;
        this.timeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}