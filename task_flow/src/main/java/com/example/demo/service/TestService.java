package com.example.demo.service;

import com.example.demo.model.dto.TestDto;
import com.example.demo.model.request.TestRequest;

import java.util.List;

public interface TestService {
    TestDto createTest(TestRequest testRequest);
    List<TestDto> listTest();
    TestDto getTestById(Long id);
    TestDto updateTest(Long id, TestRequest testRequest);
    Void deleteTestById(Long id);
}
