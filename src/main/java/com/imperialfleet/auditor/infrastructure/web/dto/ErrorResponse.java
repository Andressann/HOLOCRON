package com.imperialfleet.auditor.infrastructure.web.dto;

public record ErrorResponse(String error, String message, int status) {
}
