
package com.example.demo.service;

import com.example.demo.dto.TodoRequest;
import com.example.demo.dto.TodoResponse;
import com.example.demo.entity.Todo;
import com.example.demo.repository.TodoRepository;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    private TodoResponse mapToResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.isCompleted()
        );
    }

    // Create Todo
    @CacheEvict(
        cacheNames = {"todos", "todoById"},
        allEntries = true
    )
    public TodoResponse addTodo(TodoRequest request) {

        Todo todo = new Todo(request.getTitle(), false);

        return mapToResponse(todoRepository.save(todo));
    }

    // Get All Todos
    @Cacheable(
        cacheNames = "todos",
        key = "'all'"
    )
    public List<TodoResponse> getAllTodos() {

        return todoRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Todo By ID
    @Cacheable(
        cacheNames = "todoById",
        key = "#id"
    )
    public Optional<TodoResponse> getTodoById(Long id) {

        return todoRepository.findById(id)
                .map(this::mapToResponse);
    }

    // Update Todo
    @CacheEvict(
        cacheNames = {"todos", "todoById"},
        allEntries = true
    )
    public Optional<TodoResponse> updateTodo(
            Long id, TodoRequest request) {

        return todoRepository.findById(id)
                .map(todo -> {
                    todo.setTitle(request.getTitle());

                    return mapToResponse(
                        todoRepository.save(todo)
                    );
                });
    }

    // Complete Todo
    @CacheEvict(
        cacheNames = {"todos", "todoById"},
        allEntries = true
    )
    public Optional<TodoResponse> completeTodo(Long id) {

        return todoRepository.findById(id)
                .map(todo -> {
                    todo.setCompleted(true);

                    return mapToResponse(
                        todoRepository.save(todo)
                    );
                });
    }

    // Delete Todo
    @CacheEvict(
        cacheNames = {"todos", "todoById"},
        allEntries = true
    )
    public boolean deleteTodo(Long id) {

        if (!todoRepository.existsById(id)) {
            return false;
        }

        todoRepository.deleteById(id);
        return true;
    }
}
