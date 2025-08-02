package com.example.user_service.service;

import com.example.common.user.UserProto;
import com.example.user_service.dto.UserResponseDto;
import com.example.user_service.entity.User;
import com.example.user_service.mapper.UserMapper;
import com.example.user_service.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserResponseDto getByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(EntityNotFoundException::new);
        return userMapper.toDto(user);
    }

    @Transactional
    public UserProto.UserRole createUser(UserProto.UserCreatedEvent event) {
        Optional<User> existingUser = userRepository.findByEmail(event.getEmail());
        if (existingUser.isEmpty()) {
            User newUser = userMapper.toEntity(event);
            newUser.setRole("USER");
            userRepository.save(newUser);
            return getRole("USER");
        }
        return getRole(existingUser.get().getRole());
    }

    private UserProto.UserRole getRole(String role) {
        return UserProto.UserRole.newBuilder()
                .setRole(role)
                .build();
    }

    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream().map(userMapper::toDto).toList();
    }
}

