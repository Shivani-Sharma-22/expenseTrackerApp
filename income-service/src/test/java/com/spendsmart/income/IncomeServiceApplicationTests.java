package com.spendsmart.income;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import static org.assertj.core.api.Assertions.assertThat;

class IncomeServiceApplicationTests {

    @Test
    void applicationClassHasExpectedSpringAnnotations() {
        assertThat(IncomeServiceApplication.class).hasAnnotation(SpringBootApplication.class);
        assertThat(IncomeServiceApplication.class).hasAnnotation(EnableDiscoveryClient.class);
    }
}
