package com.nhi.experiment.models.report5.pipeline;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Nhi5ExperimentConfiguration {
    @Bean
    public Nhi5ExperimentRunner nhi5ExperimentRunner() {
        return new Nhi5ExperimentRunner();
    }
}
