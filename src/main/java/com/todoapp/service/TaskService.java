package com.todoapp.service;

import com.todoapp.dto.TaskRequest;
import com.todoapp.dto.TaskResponse;
import com.todoapp.model.Priority;
import com.todoapp.model.Status;
import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskResponse createTask(TaskRequest request, String userId) {
        Task task = Task.builder()
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(request.getStatus())
                .deadline(request.getDeadline())
                .createdAt(LocalDateTime.now())
                .userId(userId)
                .build();

        Task saved = taskRepository.save(task);
        return mapToResponse(saved);
    }

    public List<TaskResponse> getTasks(String userId,
                                       Priority priority,
                                       Status status,
                                       LocalDate deadline,
                                       String sortBy,
                                       String direction) {

        List<Task> tasks = taskRepository.findByUserId(userId);

        // Apply filters
        if (priority != null) {
            tasks = tasks.stream()
                    .filter(t -> t.getPriority() == priority)
                    .collect(Collectors.toList());
        }
        if (status != null) {
            tasks = tasks.stream()
                    .filter(t -> t.getStatus() == status)
                    .collect(Collectors.toList());
        }
        if (deadline != null) {
            tasks = tasks.stream()
                    .filter(t -> t.getDeadline() != null && t.getDeadline().isEqual(deadline))
                    .collect(Collectors.toList());
        }

        // Apply sorting
        if (sortBy != null) {
            Comparator<Task> comparator = getComparator(sortBy);
            if (comparator != null) {
                if ("desc".equalsIgnoreCase(direction)) {
                    comparator = comparator.reversed();
                }
                tasks.sort(comparator);
            }
        }

        return tasks.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public boolean deleteTask(String taskId, String userId) {
        return taskRepository.findById(taskId)
                .filter(task -> task.getUserId().equals(userId))
                .map(task -> {
                    taskRepository.delete(task);
                    return true;
                })
                .orElse(false);
    }

    private Comparator<Task> getComparator(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "priority" -> Comparator.comparing(Task::getPriority);
            case "status" -> Comparator.comparing(Task::getStatus);
            case "deadline" -> Comparator.comparing(Task::getDeadline,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            default -> null;
        };
    }

    private TaskResponse mapToResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .description(task.getDescription())
                .priority(task.getPriority())
                .status(task.getStatus())
                .deadline(task.getDeadline())
                .createdAt(task.getCreatedAt())
                .build();
    }
}
