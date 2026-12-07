package krap.com.service.impl;

import krap.com.common.exception.BusinessException;
import krap.com.domain.entity.User;
import krap.com.domain.enums.ResultCode;
import krap.com.mapper.UserMapper;
import krap.com.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Slf4j
@Service
public class UserServiceImpl implements IUserService {
    
    @Autowired
    private UserMapper userServiceMapper;
    
    @Override
    @Transactional
    public String create(User user) {
        if(user == null || !StringUtils.hasText(user.getUsername())) {
            throw new BusinessException(ResultCode.USERNAME_NULL);
        }
        user.setId(null);

        LocalDateTime now = LocalDateTime.now();
        user.setCreated(now);
        user.setUpdated(now);
        try{
            int insert = userServiceMapper.insert(user);
            if(insert <= 0) {
                throw new BusinessException(ResultCode.USER_CREATE_ERROR);
            }
            return user.getId().toString();
        }catch (DuplicateKeyException e){
            throw new BusinessException(ResultCode.USER_EXITS);
        }catch (DataAccessException ex) {
            // 保留完整数据库异常日志，但不要把数据库细节返回给前端
            log.error("创建用户失败，username={}", user.getUsername(), ex);
            throw new BusinessException(ResultCode.USER_CREATE_ERROR);
        }
    }
}
