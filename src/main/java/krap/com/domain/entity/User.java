package krap.com.domain.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class User {

    private Long id;

    private String username;

    private LocalDateTime created;

    private LocalDateTime updated;
}
