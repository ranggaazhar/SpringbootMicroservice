package com.trainingSpringboot.demo.service.impl;

import com.trainingSpringboot.demo.dto.request.ReqLoginDto;
import com.trainingSpringboot.demo.dto.response.ResLoginDto;
import com.trainingSpringboot.demo.entity.UserEntity;
import com.trainingSpringboot.demo.exception.NotFoundException;
import com.trainingSpringboot.demo.exception.UnauthorizedException;
import com.trainingSpringboot.demo.repository.UserRepository;
import com.trainingSpringboot.demo.service.AuthService;
import com.trainingSpringboot.demo.util.JwtUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public ResLoginDto loginUser(ReqLoginDto reqLoginDto) {
        UserEntity user = userRepository.findByEmail(reqLoginDto.getEmail())
                .orElseThrow(() -> new NotFoundException("User Not Found"));
        if(!user.getPassword().equals(reqLoginDto.getPassword())){
            throw new UnauthorizedException("Email atau password salah");
        }
        String token = jwtUtil.generateToken(user.getEmail(),user.getId());

        return ResLoginDto.builder()
                .email(user.getEmail())
                .token(token)
                .build();
    }
}
