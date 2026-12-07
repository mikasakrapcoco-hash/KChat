package krap.com.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    private Long id;

    private String username;

    private LocalDateTime created;

    private LocalDateTime updated;
}
