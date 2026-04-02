package com.imperialfleet.auditor.infrastructure.config;

import com.fasterxml.uuid.Generators;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Provides a time-ordered UUID v7 generator as a Spring bean.
 * <p>
 * UUID v7 (time-based epoch) produces monotonically increasing values,
 * which improves B-tree index performance compared to random UUID v4.
 */
@Configuration
public class UuidGeneratorConfig {

    @Bean
    public Supplier<UUID> uuidSupplier() {
        return () -> Generators.timeBasedEpochGenerator().generate();
    }
}
