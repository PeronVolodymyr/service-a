package com.example.servicea.api.dto;

import com.example.servicea.client.serviceb.ServiceBInfoResponse;

public record AggregateResponse(String service, String message, ServiceBInfoResponse serviceB) {
}
