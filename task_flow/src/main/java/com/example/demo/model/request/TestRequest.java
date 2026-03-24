package com.example.demo.model.request;

import com.example.demo.model.entity.Test;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TestRequest {
    private String test_name;

    public Test toEntity(){
        return new Test(null, this.test_name);
    }
}
