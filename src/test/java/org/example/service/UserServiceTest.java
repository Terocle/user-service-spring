package org.example.service;

import org.example.dto.UserCreateRequest;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.entity.UserEntity;
import org.example.exception.DuplicateEmailException;
import org.example.exception.UserNotFoundException;
import org.example.mapper.UserMapper;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Spy
    private UserMapper userMapper = new UserMapper();

    @InjectMocks
    private UserService userService;

    @Test
    void create_shouldNormalizeEmailAndSave() {
        UserCreateRequest request = new UserCreateRequest("  Ivan  ", "  Ivan@Example.COM ", 25);
        when(userRepository.existsByEmailIgnoreCase("ivan@example.com")).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);
            setIdAndCreatedAt(entity, 1L);
            return entity;
        });

        UserResponse response = userService.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Ivan");
        assertThat(response.getEmail()).isEqualTo("ivan@example.com");
        assertThat(response.getAge()).isEqualTo(25);
        verify(userRepository).existsByEmailIgnoreCase("ivan@example.com");
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void create_shouldThrowDuplicateEmailWhenExistsIgnoreCase() {
        UserCreateRequest request = new UserCreateRequest("Ivan", "IVAN@example.com", 25);
        when(userRepository.existsByEmailIgnoreCase("ivan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(DuplicateEmailException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void findById_shouldThrowNotFoundWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(99L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnMappedList() {
        UserEntity first = new UserEntity("Ivan", "ivan@example.com", 25);
        setIdAndCreatedAt(first, 1L);
        when(userRepository.findAll()).thenReturn(List.of(first));

        List<UserResponse> result = userService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getEmail()).isEqualTo("ivan@example.com");
    }

    @Test
    void update_shouldAllowKeepingOwnEmail() {
        UserEntity existing = new UserEntity("Ivan", "ivan@example.com", 25);
        setIdAndCreatedAt(existing, 1L);
        UserUpdateRequest request = new UserUpdateRequest("Ivan Updated", "IVAN@example.com", 26);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("ivan@example.com", 1L)).thenReturn(false);

        UserResponse updated = userService.update(1L, request);

        assertThat(updated.getName()).isEqualTo("Ivan Updated");
        assertThat(updated.getEmail()).isEqualTo("ivan@example.com");
        assertThat(updated.getAge()).isEqualTo(26);
    }

    @Test
    void update_shouldThrowDuplicateWhenEmailBelongsToAnotherUser() {
        UserEntity existing = new UserEntity("Ivan", "ivan@example.com", 25);
        setIdAndCreatedAt(existing, 1L);
        UserUpdateRequest request = new UserUpdateRequest("Ivan", "other@example.com", 25);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("other@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> userService.update(1L, request))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void delete_shouldThrowNotFoundWhenMissing() {
        when(userRepository.findById(404L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.delete(404L))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).delete(any(UserEntity.class));
    }

    private void setIdAndCreatedAt(UserEntity entity, Long id) {
        try {
            var idField = UserEntity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);

            var createdAtField = UserEntity.class.getDeclaredField("createdAt");
            createdAtField.setAccessible(true);
            createdAtField.set(entity, LocalDateTime.of(2026, 12, 20, 12, 0));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}