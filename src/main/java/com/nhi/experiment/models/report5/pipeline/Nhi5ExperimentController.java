package com.nhi.experiment.models.report5.pipeline;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** HTTP entry point for running the NHI5 Java experiment from the Spring Boot application. */
@RestController
@RequestMapping("/api/nhi5/experiments")
public class Nhi5ExperimentController {
    private final Nhi5ExperimentRunner runner;

    public Nhi5ExperimentController(Nhi5ExperimentRunner runner) {
        this.runner = runner;
    }

    @PostMapping("/run")
    public Nhi5ExperimentSummary run() {
        return runner.runDefault();
    }
}
