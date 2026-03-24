package com.example.demo.controller;

import com.example.demo.model.dto.TestDto;
import com.example.demo.model.request.TestRequest;
import com.example.demo.model.response.ApiResponse;
import com.example.demo.service.TestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("api/v1")
public class TestController {
    private final TestService testService;

    public TestController(TestService testService) {
        this.testService = testService;
    }
    @PostMapping("/test/create")
    public ResponseEntity<ApiResponse<TestDto>>createTest(@RequestBody TestRequest testRequest){
        return new ResponseEntity<>(new ApiResponse<>(
                "Create data successfully",
                testService.createTest(testRequest),
                LocalDateTime.now()
        ), HttpStatus.OK);
    }
    @GetMapping("/test/list")
    public ResponseEntity<ApiResponse<List<TestDto>>>listAllData(){
        return new ResponseEntity<>(new ApiResponse<>(
                "List all data successfully",
                testService.listTest(),
                LocalDateTime.now()
        ),HttpStatus.OK);
    }

    @GetMapping("/test/{id}")
    public ResponseEntity<ApiResponse<TestDto>>getTestById(@RequestParam("id") Long id){
        return new ResponseEntity<>(new ApiResponse<>(
                "Get data by id successfully",
                testService.getTestById(id),
                LocalDateTime.now()
        ),HttpStatus.OK);
    }
    @PutMapping("test/edit/{id}")
    public ResponseEntity<ApiResponse<TestDto>>editTaskById(@RequestParam("id") Long id, @RequestBody TestRequest testRequest){
        return new ResponseEntity<>(new ApiResponse<>(
                "Edit test by id successfully",
                testService.updateTest(id,testRequest),
                LocalDateTime.now()
        ),HttpStatus.OK);
    }
    @DeleteMapping("/test/delete/{id}")
    public ResponseEntity<ApiResponse<Void>>deleteById(@RequestParam("id") Long id){
        return new ResponseEntity<>(new ApiResponse<>(
                "Delete test by id successfully",
                testService.deleteTestById(id),
                LocalDateTime.now()
        ),HttpStatus.OK);
    }
}
