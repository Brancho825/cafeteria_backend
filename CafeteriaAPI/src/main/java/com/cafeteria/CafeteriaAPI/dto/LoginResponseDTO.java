package com.cafeteria.CafeteriaAPI.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor // Constructor simple para crearla
public class LoginResponseDTO {
    private String token;
}