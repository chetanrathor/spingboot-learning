
package com.example.demo.controller;

import com.example.demo.dto.TodoRequest;
import com.example.demo.dto.TodoResponse;
import com.example.demo.service.TodoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.http.MediaType;
import java.util.List;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    public ResponseEntity<TodoResponse> addTodo(
            @RequestBody TodoRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(todoService.addTodo(request));
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAllTodos() {
        return ResponseEntity.ok(todoService.getAllTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(
            @PathVariable Long id) {

        return todoService.getTodoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable Long id,
            @RequestBody TodoRequest request) {

        return todoService.updateTodo(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<TodoResponse> completeTodo(
            @PathVariable Long id) {

        return todoService.completeTodo(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(
            @PathVariable Long id) {

        if (todoService.deleteTodo(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    
@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public SseEmitter streamTodos() {

    logger.info("New Todo streaming connection established");

    SseEmitter emitter = new SseEmitter(0L);

    try {
        List<TodoResponse> todos = todoService.getAllTodos();

        emitter.send(
                SseEmitter.event()
                        .name("TODOS_INITIAL")
                        .data(ApiResponse.success(
                                "Initial todos fetched successfully",
                                todos
                        ))
        );

    } catch (Exception exception) {

        logger.error("Error while streaming initial todos", exception);

        emitter.completeWithError(exception);
    }

    emitter.onCompletion(() ->
            logger.info("Todo streaming connection completed")
    );

    emitter.onTimeout(() -> {
        logger.warn("Todo streaming connection timed out");
        emitter.complete();
    });

    return emitter;
}

}
