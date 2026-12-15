package com.example.demo.controller;

import com.example.demo.dto.TodoResponse;
import com.example.demo.dto.websocket.TodoSocketEvent;
import com.example.demo.dto.websocket.TodoSocketRequest;
import com.example.demo.dto.TodoRequest;
import com.example.demo.service.TodoService;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

@Controller
public class TodoWebSocketController {

    private final TodoService todoService;
    private final SimpMessagingTemplate messagingTemplate;

    public TodoWebSocketController(
            TodoService todoService,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.todoService = todoService;
        this.messagingTemplate = messagingTemplate;
    }

    // Frontend sends: /app/todos.add
    @MessageMapping("/todos.add")
    public void addTodo(TodoSocketRequest request) {

        TodoRequest todoRequest =
                new TodoRequest(request.title());

        TodoResponse savedTodo =
                todoService.addTodo(todoRequest);

        TodoSocketEvent event =
                new TodoSocketEvent("TODO_ADDED", savedTodo);

        // Broadcast to every connected frontend
        messagingTemplate.convertAndSend(
                "/topic/todos",
                event
        );
    }

    // Frontend sends: /app/todos.get
    @MessageMapping("/todos.get")
    public void getTodos(Principal principal) {

        List<TodoResponse> todos =
                todoService.getAllTodos();

        // Send the shared Todo list to the requesting user
        messagingTemplate.convertAndSendToUser(
                principal.getName(),
                "/queue/todos",
                todos
        );
    }
}
