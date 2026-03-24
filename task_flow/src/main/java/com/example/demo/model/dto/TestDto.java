package com.example.demo.model.dto;

import com.example.demo.model.response.UserMemberResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TestDto {
    private Long id;
    private String test_name;
}
