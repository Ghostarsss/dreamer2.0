package com.dreamer.messageservice.feign;

import cn.dev33.satoken.util.SaResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "user-service")
public interface UserFeignClient {

    @GetMapping("/users/{userId}")
    public SaResult queryUserById(@PathVariable("userId") String userId);

    @GetMapping("/users/all-admin")
    public SaResult listAdmin();

    @PostMapping("/users/batch-query-user")
    public SaResult batchQueryUserByUserId(@RequestBody List<String> userIds);

}
