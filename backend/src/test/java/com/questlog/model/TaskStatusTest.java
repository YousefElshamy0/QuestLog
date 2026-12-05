package com.questlog.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class TaskStatusTest {

    @ParameterizedTest(name = "{0} -> {1} allowed: {2}")
    @CsvSource({
            "TODO, IN_PROGRESS, true",
            "IN_PROGRESS, DONE, true",
            "IN_PROGRESS, TODO, true",
            "DONE, IN_PROGRESS, true",
            "TODO, DONE, false",
            "DONE, TODO, false",
            "TODO, TODO, false",
            "DONE, DONE, false"
    })
    void canMoveTo_onlyAllowsOneStep(TaskStatus from, TaskStatus to, boolean allowed) {
        assertThat(from.canMoveTo(to)).isEqualTo(allowed);
    }
}
