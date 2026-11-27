CREATE DATABASE IF NOT EXISTS kc_db
    DEFAULT CHARACTER SET utf8mb4;

USE kc_db;

-- 用户表
CREATE TABLE users (
                       id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                       username VARCHAR(64) NOT NULL COMMENT '用户名，第一版作为唯一标识',
                       created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                           COMMENT '创建时间',
                       updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) comment '更新时间' on update current_timestamp,
                       PRIMARY KEY (id),
                       UNIQUE KEY uk_users_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';


-- 私聊消息表
CREATE TABLE messages (
                          id BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
                          sender_id BIGINT NOT NULL COMMENT '发送者ID',
                          receiver_id BIGINT NOT NULL COMMENT '接收者ID',
                          content VARCHAR(2000) NOT NULL COMMENT '纯文本消息内容',
                          created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
                              COMMENT '服务端保存时间',

                          PRIMARY KEY (id),

                          KEY idx_messages_sender_receiver_id (sender_id, receiver_id, id),

                          CONSTRAINT fk_messages_sender
                              FOREIGN KEY (sender_id) REFERENCES users (id)
                                  ON DELETE RESTRICT,

                          CONSTRAINT fk_messages_receiver
                              FOREIGN KEY (receiver_id) REFERENCES users (id)
                                  ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '私聊消息表';