package com.trainingSpringboot.demo.service.impl;

import com.trainingSpringboot.demo.dto.request.ReqCreateUserDto;
import com.trainingSpringboot.demo.dto.response.BaseResponse;
import com.trainingSpringboot.demo.dto.response.ResCreateUserDto;
import com.trainingSpringboot.demo.dto.response.ResDetailPokemonDto;
import com.trainingSpringboot.demo.dto.response.ResDetailUserDto;
import com.trainingSpringboot.demo.entity.UserEntity;
import com.trainingSpringboot.demo.exception.BadResquestException;
import com.trainingSpringboot.demo.exception.NotFoundException;
import com.trainingSpringboot.demo.repository.UserRepository;
import com.trainingSpringboot.demo.rest.PokemonClient;
import com.trainingSpringboot.demo.service.UserService;
import jakarta.persistence.Id;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PokemonClient pokemonClient;

    public UserServiceImpl(UserRepository userRepository, PokemonClient pokemonClient) {
        this.userRepository = userRepository;
        this.pokemonClient = pokemonClient;
    }


    @Override
    public ResCreateUserDto createUser(ReqCreateUserDto reqCreateUserDto) {

        boolean userExsist = userRepository.existsByEmail(reqCreateUserDto.getEmail());
        if(userExsist){
            throw new BadResquestException("Email Tidak Tersedia");
        }


        UserEntity user = new UserEntity();
        user.setEmail(reqCreateUserDto.getEmail());
        user.setPassword(reqCreateUserDto.getPassword());
        user.setFirstName(reqCreateUserDto.getFirstName());
        user.setLastName(reqCreateUserDto.getLastName());
        user.setPhoneNumber(reqCreateUserDto.getPhoneNumber());

        UserEntity savedUser = userRepository.save(user);

        ResCreateUserDto response = new ResCreateUserDto();
        response.setFullName(savedUser.getFirstName() + " " + user.getLastName());

        return response;
    }

    @Override
    public ResDetailUserDto getDetailuser(Long id) {
        Optional<UserEntity>userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()){
            throw new NotFoundException("Id tidak ditemukan");
        }
        UserEntity user = userOpt.get();
//        ResDetailUserDto response = new ResDetailUserDto();
//        response.setFullName(user.getFirstName()+ " " + user.getLastName());
//        response.setPhoneNumber(user.getPhoneNumber());
//        return response;
        return ResDetailUserDto.builder()
                .fullName(user.getFirstName() + " "+ user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .build();
    }

    @Override
    public ResDetailPokemonDto getDetailPokemon(String pokemonId) {
        BaseResponse<ResDetailPokemonDto> response = pokemonClient.getPokemonById(pokemonId);
        return response.getData();
    }
}
