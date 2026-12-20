package org.example.controller;

import org.example.dto.UserResponse;
import org.example.exception.DuplicateEmailException;
import org.example.exception.GlobalExceptionHandler;
import org.example.exception.UserNotFoundException;
import org.example.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void create_shouldReturn201() throws Exception {
        UserResponse response = new UserResponse(
                1L, "Ivan", "ivan@example.com", 25, LocalDateTime.of(2026, 12, 20, 12, 0)
        );
        when(userService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ivan",
                                  "email": "ivan@example.com",
                                  "age": 25
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ivan@example.com"));
    }

    @Test
    void create_shouldReturn400OnInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "age": -1
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void create_shouldReturn409OnDuplicateEmail() throws Exception {
        when(userService.create(any())).thenThrow(new DuplicateEmailException("ivan@example.com"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ivan",
                                  "email": "ivan@example.com",
                                  "age": 25
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void findAll_shouldReturn200() throws Exception {
        UserResponse response = new UserResponse(
                1L, "Ivan", "ivan@example.com", 25, LocalDateTime.of(2026, 12, 20, 12, 0)
        );
        when(userService.findAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ivan"));
    }

    @Test
    void findById_shouldReturn404WhenMissing() throws Exception {
        when(userService.findById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_shouldReturn200() throws Exception {
        UserResponse updated = new UserResponse(
                1L, "Ivan New", "ivan@example.com", 26, LocalDateTime.of(2026, 12, 20, 12, 0)
        );
        when(userService.update(eq(1L), any())).thenReturn(updated);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Ivan New",
                              "email": "ivan@example.com",
                              "age": 26
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ivan New"))
                .andExpect(jsonPath("$.age").value(26));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        doNothing().when(userService).delete(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }
}