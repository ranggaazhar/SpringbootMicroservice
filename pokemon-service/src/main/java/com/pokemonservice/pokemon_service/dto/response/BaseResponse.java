package com.pokemonservice.pokemon_service.dto.response;

import lombok.Data;

import java.util.UUID;

@Data
public class BaseResponse<T> {
    private UUID reqId = UUID.randomUUID();
    private String status = "T";
    private String message = "success";
    private T data;
}