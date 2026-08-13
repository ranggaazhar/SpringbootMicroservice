package com.trainingSpringboot.demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ResDetailUserDto {
    private String fullName;
    private String phoneNumber;
}
