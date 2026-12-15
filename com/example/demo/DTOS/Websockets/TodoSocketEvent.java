package com.example.demo.dto.websocket;

import com.example.demo.dto.TodoResponse;

public record TodoSocketEvent(
        String eventType,
        TodoResponse data
) {
}
