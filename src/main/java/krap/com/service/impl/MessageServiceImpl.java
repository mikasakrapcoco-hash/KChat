package krap.com.service.impl;

import krap.com.common.exception.BusinessException;
import krap.com.domain.entity.Message;
import krap.com.domain.enums.ResultCode;
import krap.com.mapper.MessageMapper;
import krap.com.service.IMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class MessageServiceImpl implements IMessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public String save(Message message) {
        LocalDateTime now = LocalDateTime.now();
        message.setId(null);
        message.setCreated(now);
        try{
            int insert = messageMapper.insert(message);
            if(insert <= 0){
                throw new BusinessException(ResultCode.MESSAGE_SAVE_FAIL);
            }
            return message.getId().toString();
        }catch (DataAccessException ex) {
            log.error("信息保存失败",ex);
            throw new BusinessException(ResultCode.MESSAGE_SAVE_FAIL);
        }
    }
}
