package com.nhi.experiment.nhi5;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Nhi5ExperimentConfiguration {
    @Bean
    public Nhi5ExperimentRunner nhi5ExperimentRunner() {
        return new Nhi5ExperimentRunner();
    }
}
