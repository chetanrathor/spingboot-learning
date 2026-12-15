
package com.example.demo.service;

import com.example.demo.dto.TodoRequest;
import com.example.demo.dto.TodoResponse;
import com.example.demo.entity.Todo;
import com.example.demo.repository.TodoRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // Entity to DTO conversion
    private TodoResponse mapToResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.isCompleted()
        );
    }

    // Create Todo
    public TodoResponse addTodo(TodoRequest request) {
        Todo todo = new Todo(request.getTitle(), false);

        Todo savedTodo = todoRepository.save(todo);

        return mapToResponse(savedTodo);
    }

    // Get All Todos
    public List<TodoResponse> getAllTodos() {
        return todoRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Todo By ID
    public Optional<TodoResponse> getTodoById(Long id) {
        return todoRepository.findById(id)
                .map(this::mapToResponse);
    }

    // Update Todo
    public Optional<TodoResponse> updateTodo(
            Long id, TodoRequest request) {

        return todoRepository.findById(id)
                .map(todo -> {
                    todo.setTitle(request.getTitle());

                    Todo updatedTodo = todoRepository.save(todo);

                    return mapToResponse(updatedTodo);
                });
    }

    // Complete Todo
    public Optional<TodoResponse> completeTodo(Long id) {
        return todoRepository.findById(id)
                .map(todo -> {
                    todo.setCompleted(true);

                    Todo updatedTodo = todoRepository.save(todo);

                    return mapToResponse(updatedTodo);
                });
    }

    // Delete Todo
    public boolean deleteTodo(Long id) {
        if (!todoRepository.existsById(id)) {
            return false;
        }

        todoRepository.deleteById(id);
        return true;
    }
}
