package com.pokemonservice.pokemon_service.controller;

import com.pokemonservice.pokemon_service.dto.request.ReqCreatePokemonDto;
import com.pokemonservice.pokemon_service.dto.response.BaseResponse;
import com.pokemonservice.pokemon_service.dto.response.ResImageUrl;
import com.pokemonservice.pokemon_service.dto.response.ResPokemonDto;
import com.pokemonservice.pokemon_service.service.PokemonService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/rest/v1/pokemon")
public class PokemonController {
    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @PostMapping("/create-pokemon")
    public ResponseEntity<BaseResponse<ResPokemonDto>> createPokemon(
            @RequestBody
            ReqCreatePokemonDto reqCreatePokemonDto){
        ResPokemonDto resPokemonDto = pokemonService.createPokemon(reqCreatePokemonDto);
        BaseResponse response = new BaseResponse();
        response.setData(resPokemonDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pokemon/{id}")

    public ResponseEntity<BaseResponse<ResPokemonDto>>getpokemonbyId(
            @PathVariable String id
    ){

        ResPokemonDto resPokemonDto = pokemonService.getDetailPokemon(id);
        BaseResponse<ResPokemonDto> response = new BaseResponse<>();
        response.setMessage("Success get pokemon by id");
        response.setData(resPokemonDto);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/all")
    public ResponseEntity<BaseResponse<List<ResPokemonDto>>> getAllPokemon(){
        List<ResPokemonDto> respAllPokemon = pokemonService.getAllPokemon();
        BaseResponse<List<ResPokemonDto>> response = new BaseResponse<>();
        response.setMessage("Success get all pokemon");
        response.setData(respAllPokemon);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/syncdata")
    public ResponseEntity<BaseResponse<Object>>  createSyncPokemon(){
       pokemonService.createPokemonByThirdParty();
       BaseResponse response = new BaseResponse();
       response.setMessage("Success get all pokemon sync");
       response.setData(null);
       return ResponseEntity.ok(response);
    }
    @GetMapping("/image")
    public ResponseEntity<BaseResponse<ResImageUrl>> getImageUrl(
            @RequestParam(name = "id") String id,
            @RequestParam(name = "size") String size) {
        ResImageUrl resImageUrl = pokemonService.getImageUrl(id, size);
        BaseResponse<ResImageUrl> response = new BaseResponse<>();
        response.setMessage("Success get pokemon by id");
        response.setData(resImageUrl);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/image/{pokemonId}")
    public ResponseEntity<BaseResponse<String>>uploadImage(
            @PathVariable String pokemonId,
            @RequestParam ("file")MultipartFile file
            ){
        pokemonService.uploadPokemonImage(file, pokemonId);
        BaseResponse<String> response = new BaseResponse<>();
        response.setMessage("Image Uploaded");
        response.setData(pokemonId);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/image/download/{filename}")
    public void downloadImage(
            @PathVariable String filename,
            HttpServletResponse response
    ){
        pokemonService.downloadPokemonImage(filename,response);
    }
}
