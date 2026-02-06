package com.todoapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tasks")
public class Task {

    @Id
    private String id;

    private String description;

    @Builder.Default
    private Priority priority = Priority.NORMAL;

    @Builder.Default
    private Status status = Status.NOT_STARTED;

    private LocalDate deadline;

    private LocalDateTime createdAt;

    private String userId;
}
