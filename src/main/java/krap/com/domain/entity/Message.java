package krap.com.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message {

    private Long id;

    private Long senderId;

    private Long receiverId;

    private String content;

    private LocalDateTime created;

    private String senderName;
    private String receiverName;
}
