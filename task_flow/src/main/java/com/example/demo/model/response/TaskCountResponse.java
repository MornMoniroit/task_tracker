package com.example.demo.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskCountResponse {
    private Integer progress_count;
    private Integer complete_count;
    private Integer todo_count;
}
