package com.spendsmart.auth.client;


import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;


@FeignClient(name = "category-service")
public interface CategoryClient {

    @PostMapping("/api/categories/user/{userId}/defaults")
    void initDefaultCategories(@PathVariable("userId") Long userId);
}
