package krap.com.controller;

import krap.com.common.ApiResponse;
import krap.com.domain.entity.Message;
import krap.com.service.IMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private IMessageService messageService;

    @PostMapping("/save")
    public ApiResponse saveMessage(@RequestBody Message message) {
        return ApiResponse.success(messageService.save(message),null);
    }

}
