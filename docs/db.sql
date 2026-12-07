CREATE DATABASE IF NOT EXISTS kc_db
    DEFAULT CHARACTER SET utf8mb4;

USE kc_db;

-- 用户表
CREATE TABLE users (
                       id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                       username VARCHAR(64) NOT NULL COMMENT '用户名，第一版作为唯一标识',
                       created DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
                       updated DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
                       PRIMARY KEY (id),
                       UNIQUE KEY uk_users_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';


-- 私聊消息表
CREATE TABLE messages (
                          id BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
                          sender_id BIGINT NOT NULL COMMENT '发送者ID',
                          receiver_id BIGINT NOT NULL COMMENT '接收者ID',
                          content VARCHAR(2000) NOT NULL COMMENT '纯文本消息内容',
                          created DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '服务端保存时间',
                          sender_name VARCHAR(64) NOT NULL COMMENT '发送人姓名',
                          receiver_name VARCHAR(64) NOT NULL COMMENT '接收人姓名',
                          PRIMARY KEY (id),
                          KEY idx_messages_sender_receiver_id (sender_id, receiver_id, id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '私聊消息表';