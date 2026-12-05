package com.questlog.dto;

public record SummaryResponse(long total, long todo, long inProgress, long done) {

    public static SummaryResponse of(long todo, long inProgress, long done) {
        return new SummaryResponse(todo + inProgress + done, todo, inProgress, done);
    }
}
