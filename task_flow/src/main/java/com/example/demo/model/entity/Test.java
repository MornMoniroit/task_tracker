package com.example.demo.model.entity;

import com.example.demo.model.dto.TestDto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "test")
public class Test {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String test_name;

    public TestDto toDto(){
        return new TestDto(this.id, this.test_name);
    }
}
