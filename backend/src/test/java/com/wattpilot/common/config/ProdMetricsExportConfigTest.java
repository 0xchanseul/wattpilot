package com.wattpilot.common.config;

import io.micrometer.registry.otlp.OtlpMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.micrometer.metrics.autoconfigure.CompositeMeterRegistryAutoConfiguration;
import org.springframework.boot.micrometer.metrics.autoconfigure.MetricsAutoConfiguration;
import org.springframework.boot.micrometer.metrics.autoconfigure.export.otlp.OtlpMetricsExportAutoConfiguration;
import org.springframework.boot.opentelemetry.autoconfigure.OpenTelemetryProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the Grafana Cloud metrics export wiring in application-prod.yml: it must stay off unless
 * it is explicitly enabled, and it must push to the configured endpoint when it is.
 */
class ProdMetricsExportConfigTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withUserConfiguration(OpenTelemetryPropertiesConfig.class)
            .withPropertyValues("spring.profiles.active=prod")
            .withConfiguration(AutoConfigurations.of(
                    MetricsAutoConfiguration.class,
                    CompositeMeterRegistryAutoConfiguration.class,
                    OtlpMetricsExportAutoConfiguration.class));

    @Test
    void exportIsOffByDefaultInProd() {
        runner.run(context -> assertThat(context).doesNotHaveBean(OtlpMeterRegistry.class));
    }

    @Test
    void exportsToTheConfiguredEndpointWhenEnabled() {
        runner.withPropertyValues(
                        "GRAFANA_OTLP_ENABLED=true",
                        "GRAFANA_OTLP_ENDPOINT=https://otlp.example.test/otlp",
                        "GRAFANA_OTLP_AUTHORIZATION=Basic dGVzdDp0ZXN0")
                .run(context -> {
                    assertThat(context).hasSingleBean(OtlpMeterRegistry.class);
                    assertThat(context.getEnvironment()
                            .getProperty("management.otlp.metrics.export.url"))
                            .isEqualTo("https://otlp.example.test/otlp/v1/metrics");
                });
    }

    @EnableConfigurationProperties(OpenTelemetryProperties.class)
    static class OpenTelemetryPropertiesConfig {
    }
}
