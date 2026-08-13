package com.trainingSpringboot.demo.service;

import com.trainingSpringboot.demo.dto.request.ReqLoginDto;
import com.trainingSpringboot.demo.dto.response.ResLoginDto;

public interface AuthService {
    ResLoginDto loginUser(ReqLoginDto reqLoginDto);
}
