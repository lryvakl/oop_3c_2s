package com.testing.model;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    private Long id;
    private String username;
    private String password;
    private Role role;
}
