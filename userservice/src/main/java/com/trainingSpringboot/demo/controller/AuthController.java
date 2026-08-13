package com.trainingSpringboot.demo.controller;

import com.trainingSpringboot.demo.dto.request.ReqLoginDto;
import com.trainingSpringboot.demo.dto.response.BaseResponse;
import com.trainingSpringboot.demo.dto.response.ResLoginDto;
import com.trainingSpringboot.demo.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rest/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<BaseResponse<ResLoginDto>>loginUser(
            @RequestBody ReqLoginDto request
            ){
        ResLoginDto resLoginDto = authService.loginUser(request);
        BaseResponse<ResLoginDto>response = new BaseResponse<>();
        response.setMessage("Success Login User");
        response.setData(resLoginDto);
        return ResponseEntity.ok(response);
    }

}
