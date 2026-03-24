package com.example.demo.serviceImpl;

import com.example.demo.model.dto.TestDto;
import com.example.demo.model.entity.Test;
import com.example.demo.model.request.TestRequest;
import com.example.demo.repository.TestRepository;
import com.example.demo.service.TestService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TestServiceImpl implements TestService {
    private final TestRepository testRepository;

    public TestServiceImpl(TestRepository testRepository) {
        this.testRepository = testRepository;
    }

    @Override
    public TestDto createTest(TestRequest testRequest) {

        Test test = testRequest.toEntity();
        return testRepository.save(test).toDto();
    }

    @Override
    public List<TestDto> listTest() {
        return testRepository.findAll().stream().map(Test::toDto).collect(Collectors.toList());
    }

    @Override
    public TestDto getTestById(Long id) {
        Test test = testRepository.findById(id).orElseThrow(()-> new RuntimeException("id not found"));
        return test.toDto();
    }

    @Override
    public TestDto updateTest(Long id, TestRequest testRequest) {
        Optional<Test> optionalTest = testRepository.findById(id);
        if (optionalTest.isPresent()){
            Test test = optionalTest.get();
            test.setTest_name(testRequest.getTest_name());
            return testRepository.save(test).toDto();
        }else {
            throw  new RuntimeException("id not found");
        }

    }

    @Override
    public Void deleteTestById(Long id) {
        Test test = testRepository.findById(id).orElseThrow(()-> new RuntimeException("Id not found"));
         testRepository.deleteById(test.getId());
         return null;
    }
}
