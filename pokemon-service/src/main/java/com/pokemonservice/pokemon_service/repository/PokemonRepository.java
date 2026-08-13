package com.pokemonservice.pokemon_service.repository;

import com.pokemonservice.pokemon_service.entity.PokemonEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PokemonRepository extends JpaRepository<PokemonEntity, String> {
}
