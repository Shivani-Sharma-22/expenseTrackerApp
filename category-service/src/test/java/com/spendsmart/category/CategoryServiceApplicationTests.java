package com.spendsmart.category;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import static org.assertj.core.api.Assertions.assertThat;

class CategoryServiceApplicationTests {

    @Test
    void applicationClassHasExpectedSpringAnnotations() {
        assertThat(CategoryServiceApplication.class).hasAnnotation(SpringBootApplication.class);
        assertThat(CategoryServiceApplication.class).hasAnnotation(EnableCaching.class);
        assertThat(CategoryServiceApplication.class).hasAnnotation(EnableDiscoveryClient.class);
    }
}
