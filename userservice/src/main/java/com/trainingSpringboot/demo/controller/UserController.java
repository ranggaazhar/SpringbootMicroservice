package com.trainingSpringboot.demo.controller;

import com.trainingSpringboot.demo.dto.request.ReqCreateUserDto;
import com.trainingSpringboot.demo.dto.response.BaseResponse;
import com.trainingSpringboot.demo.dto.response.ResCreateUserDto;
import com.trainingSpringboot.demo.dto.response.ResDetailPokemonDto;
import com.trainingSpringboot.demo.dto.response.ResDetailUserDto;
import com.trainingSpringboot.demo.exception.UnauthorizedException;
import com.trainingSpringboot.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rest/v1/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/register")
    public ResponseEntity<BaseResponse<ResCreateUserDto>>registerUser(
            @Valid @RequestBody
            ReqCreateUserDto reqCreateUserDto){
        ResCreateUserDto rescreateUserDto = userService.createUser(reqCreateUserDto);
        BaseResponse response = new BaseResponse();
        response.setData(rescreateUserDto);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ResDetailUserDto>> getuserbyId(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long loggedInUserId
    ){
        if (!id.equals(loggedInUserId)) {
            throw new UnauthorizedException("Anda tidak berhak mengakses data user lain!");
        }
        ResDetailUserDto resDetailUserDto = userService.getDetailuser(id);
        BaseResponse<ResDetailUserDto> response = new BaseResponse<>();
        response.setMessage("Success get user by id");
        response.setData(resDetailUserDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/param")
    public ResponseEntity<BaseResponse<ResDetailUserDto>> getUserByIdParam(
            @RequestParam Long id
    ){
        ResDetailUserDto respCreateUser = userService.getDetailuser(id);
        BaseResponse<ResDetailUserDto> response = new BaseResponse<>();
        response.setMessage("Success get user by id");
        response.setData(respCreateUser);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/pokemon/{pokemonId}")
    public ResponseEntity<BaseResponse<ResDetailPokemonDto>> getPokemonData(@PathVariable String pokemonId) {
        ResDetailPokemonDto resDetailPokemonDto = userService.getDetailPokemon(pokemonId);
        BaseResponse<ResDetailPokemonDto> response = new BaseResponse<>();
        response.setMessage("Berhasil mengambil data pokemon dari pokemon-service");
        response.setData(resDetailPokemonDto);
        return ResponseEntity.ok(response);
    }
}
