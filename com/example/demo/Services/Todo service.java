
package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class TodoService {

    private final List<Todo> todos = new ArrayList<>();
    private Long nextId = 1L;

    public Todo addTodo(String title) {
        Todo todo = new Todo(nextId++, title, false);
        todos.add(todo);
        return todo;
    }

    public List<Todo> getAllTodos() {
        return todos;
    }

    public Todo getTodoById(Long id) {
        return todos.stream()
                .filter(todo -> todo.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Todo updateTodo(Long id, String title) {
        Todo todo = getTodoById(id);

        if (todo != null) {
            todo.setTitle(title);
        }

        return todo;
    }

    public Todo completeTodo(Long id) {
        Todo todo = getTodoById(id);

        if (todo != null) {
            todo.setCompleted(true);
        }

        return todo;
    }

    public boolean deleteTodo(Long id) {
        return todos.removeIf(todo -> todo.getId().equals(id));
    }
}
