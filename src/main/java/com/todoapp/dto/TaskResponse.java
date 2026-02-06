package com.todoapp.dto;

import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private String id;
    private String description;
    private Priority priority;
    private Status status;
    private LocalDate deadline;
    private LocalDateTime createdAt;
}
