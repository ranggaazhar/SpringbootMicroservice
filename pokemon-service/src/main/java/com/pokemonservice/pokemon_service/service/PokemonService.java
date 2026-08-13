package com.pokemonservice.pokemon_service.service;

import com.pokemonservice.pokemon_service.dto.request.ReqCreatePokemonDto;
import com.pokemonservice.pokemon_service.dto.response.ResImageUrl;
import com.pokemonservice.pokemon_service.dto.response.ResPokemonDto;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PokemonService {
    List<ResPokemonDto> getAllPokemon();
    ResPokemonDto createPokemon(ReqCreatePokemonDto reqCreatePokemonDto);
    ResPokemonDto getDetailPokemon(String id);
    void createPokemonByThirdParty();
    ResImageUrl getImageUrl(String idPokemon, String size);
    void uploadPokemonImage(MultipartFile file, String PokemonId);
    void downloadPokemonImage(String PokemonId, HttpServletResponse response);
}
