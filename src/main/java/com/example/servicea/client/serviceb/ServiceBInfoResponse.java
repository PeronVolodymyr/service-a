package com.example.servicea.client.serviceb;

import java.time.Instant;

public record ServiceBInfoResponse(String service, String message, Instant timestamp) {
}
