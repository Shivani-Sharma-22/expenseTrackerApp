package com.spendsmart.notification;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationServiceApplicationTests {

    @Test
    void applicationClassHasExpectedSpringAnnotations() {
        assertThat(NotificationServiceApplication.class).hasAnnotation(SpringBootApplication.class);
        assertThat(NotificationServiceApplication.class).hasAnnotation(EnableDiscoveryClient.class);
    }
}
