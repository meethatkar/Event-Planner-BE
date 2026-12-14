package com.example.event_planner_be.dto;

import com.example.event_planner_be.entitires.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterRequest {
    @NotBlank private String fullName;
    @NotBlank @Email private String email;
    @NotBlank private String password;
    @NotNull private User.Role role; // ATTENDEE or ORGANIZER
}