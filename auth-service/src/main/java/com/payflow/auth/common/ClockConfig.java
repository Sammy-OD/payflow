package com.payflow.auth.common;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    /** The app's single source of "now". Tests can replace it with Clock.fixed(...). */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}