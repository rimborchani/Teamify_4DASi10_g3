package com.teamify.profiling_service.dto;

public record PointsEvent(
        Long transactionId,
        String studentId,
        Integer points,
        String motif
) {}
