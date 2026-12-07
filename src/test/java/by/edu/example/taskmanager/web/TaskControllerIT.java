package by.edu.example.taskmanager.web;

import by.edu.example.taskmanager.dto.ApiError;
import by.edu.example.taskmanager.dto.CreateTaskRequest;
import by.edu.example.taskmanager.dto.UpdateTaskPriorityRequest;
import by.edu.example.taskmanager.dto.UpdateTaskStatusRequest;
import by.edu.example.taskmanager.model.Task;
import by.edu.example.taskmanager.model.TaskPriority;
import by.edu.example.taskmanager.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createAndReadTaskThroughHttp() {
        ResponseEntity<Task> createdResponse = restTemplate.postForEntity("/api/tasks",
                new CreateTaskRequest("CI pipeline", "Created by integration test"), Task.class);
        assertEquals(HttpStatus.CREATED, createdResponse.getStatusCode());
        Task created = createdResponse.getBody();
        assertNotNull(created);
        assertEquals(TaskPriority.NORMAL, created.priority());

        ResponseEntity<Task> readResponse = restTemplate.getForEntity("/api/tasks/" + created.id(), Task.class);
        assertEquals(HttpStatus.OK, readResponse.getStatusCode());
    }

    @Test
    void createSupportsAllThreePriorityValues() {
        for (TaskPriority priority : TaskPriority.values()) {
            ResponseEntity<Task> response = restTemplate.postForEntity("/api/tasks", new CreateTaskRequest("Task", "", priority), Task.class);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(priority, response.getBody().priority());
        }
    }

    @Test
    void filterByPriorityReturnsOnlyMatchingTasks() {
        restTemplate.postForEntity("/api/tasks", new CreateTaskRequest("High filter test", "", TaskPriority.HIGH), Task.class);
        ResponseEntity<Task[]> response = restTemplate.getForEntity("/api/tasks?priority=HIGH", Task[].class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(Arrays.stream(response.getBody()).allMatch(task -> task.priority() == TaskPriority.HIGH));
    }

    @Test
    void unknownPriorityInQueryReturnsBadRequestApiError() {
        ResponseEntity<ApiError> response = restTemplate.getForEntity("/api/tasks?priority=URGENT", ApiError.class);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().message().contains("LOW, NORMAL, HIGH"));
    }

    @Test
    void patchChangesPriorityAndPreservesStatus() {
        Task created = restTemplate.postForObject("/api/tasks", new CreateTaskRequest("Change priority", "", TaskPriority.LOW), Task.class);
        restTemplate.exchange("/api/tasks/" + created.id() + "/status", HttpMethod.PATCH,
                new HttpEntity<>(new UpdateTaskStatusRequest(TaskStatus.IN_PROGRESS)), Task.class);

        ResponseEntity<Task> response = restTemplate.exchange("/api/tasks/" + created.id() + "/priority", HttpMethod.PATCH,
                new HttpEntity<>(new UpdateTaskPriorityRequest(TaskPriority.HIGH)), Task.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(TaskPriority.HIGH, response.getBody().priority());
        assertEquals(TaskStatus.IN_PROGRESS, response.getBody().status());
    }

    @Test
    void unknownTaskReturnsNotFound() {
        ResponseEntity<ApiError> response = restTemplate.getForEntity("/api/tasks/987654321", ApiError.class);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}