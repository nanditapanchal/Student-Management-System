package com.cf.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentRequest {
    private Integer studentId;
    private Integer sessionId;
    private List<Integer> subjectIds;

    // Getters and Setters
}

