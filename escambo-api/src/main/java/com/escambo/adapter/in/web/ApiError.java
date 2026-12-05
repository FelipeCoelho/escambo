package com.escambo.adapter.in.web;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Formato único de erro da API")
public record ApiError(int status, String error, String message, Instant timestamp, List<FieldIssue> fields) {

    public record FieldIssue(String field, String message) {
    }
}
