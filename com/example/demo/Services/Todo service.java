
package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // Create Todo
    public Todo addTodo(String title) {
        Todo todo = new Todo(title, false);
        return todoRepository.save(todo);
    }

    // Get All Todos
    public List<Todo> getAllTodos() {
        return todoRepository.findAll();
    }

    // Get Todo By ID
    public Optional<Todo> getTodoById(Long id) {
        return todoRepository.findById(id);
    }

    // Update Todo
    public Optional<Todo> updateTodo(Long id, String title) {
        return todoRepository.findById(id)
                .map(todo -> {
                    todo.setTitle(title);
                    return todoRepository.save(todo);
                });
    }

    // Complete Todo
    public Optional<Todo> completeTodo(Long id) {
        return todoRepository.findById(id)
                .map(todo -> {
                    todo.setCompleted(true);
                    return todoRepository.save(todo);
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
