package com.example.user_service.listener;

import com.example.user_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserEventListener {

    private final UserService userService;

//    @KafkaListener(topics = "user-created-events", groupId = "user-service", containerFactory = "kafkaListenerContainerFactory")
//    public void handleUserCreated(UserCreatedEvent event) {
//        userService.handleUserCreatedEvent(event);
//    }
}

