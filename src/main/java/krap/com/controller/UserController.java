package krap.com.controller;

import krap.com.common.ApiResponse;
import krap.com.domain.entity.User;
import krap.com.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private IUserService userService;

    @PostMapping("/create")
    public ApiResponse createUser(@RequestBody User user) {
        return ApiResponse.success(userService.create(user),null);
    }
}
