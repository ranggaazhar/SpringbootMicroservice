package com.trainingSpringboot.demo.rest;

import com.trainingSpringboot.demo.dto.response.BaseResponse;
import com.trainingSpringboot.demo.dto.response.ResDetailPokemonDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "pokemon-service")
public interface PokemonClient {
    @GetMapping("/pokemon/rest/v1/pokemon/pokemon/{id}")
    BaseResponse<ResDetailPokemonDto>getPokemonById(@PathVariable("id") String id);
}
