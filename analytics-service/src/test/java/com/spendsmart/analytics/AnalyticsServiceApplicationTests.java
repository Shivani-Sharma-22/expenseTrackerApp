package com.spendsmart.analytics;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsServiceApplicationTests {

    @Test
    void applicationClassHasExpectedSpringAnnotations() {
        assertThat(AnalyticsServiceApplication.class).hasAnnotation(SpringBootApplication.class);
        assertThat(AnalyticsServiceApplication.class).hasAnnotation(EnableDiscoveryClient.class);
        assertThat(AnalyticsServiceApplication.class).hasAnnotation(EnableScheduling.class);
    }
}
