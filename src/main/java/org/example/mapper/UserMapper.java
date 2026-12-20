package org.example.mapper;

import org.example.dto.UserCreateRequest;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserEntity toEntity(UserCreateRequest request) {
        return new UserEntity(
                request.getName().trim(),
                normalizeEmail(request.getEmail()),
                request.getAge()
        );
    }

    public void updateEntity(UserEntity entity, UserUpdateRequest request) {
        entity.setName(request.getName().trim());
        entity.setEmail(normalizeEmail(request.getEmail()));
        entity.setAge(request.getAge());
    }

    public UserResponse toResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getAge(),
                entity.getCreatedAt()
        );
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}