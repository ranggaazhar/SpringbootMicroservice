package com.trainingSpringboot.demo.service;

import com.trainingSpringboot.demo.dto.request.ReqCreateUserDto;
import com.trainingSpringboot.demo.dto.response.ResCreateUserDto;
import com.trainingSpringboot.demo.dto.response.ResDetailPokemonDto;
import com.trainingSpringboot.demo.dto.response.ResDetailUserDto;
import jakarta.persistence.Id;

public interface UserService {
    ResCreateUserDto createUser(ReqCreateUserDto reqCreateUserDto);
    ResDetailUserDto getDetailuser(Long id);
    ResDetailPokemonDto getDetailPokemon(String pokemonId);
}
