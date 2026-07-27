package com.vehicleservice.entity;

public enum OrderStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    DELIVERED,
    CANCELLED;

    public static boolean isValidTransition(OrderStatus from, OrderStatus to) {
        if (from == to) {
            return true; // no-op is valid, or handled gracefully
        }
        return switch (from) {
            case PENDING -> to == IN_PROGRESS || to == CANCELLED;
            case IN_PROGRESS -> to == COMPLETED || to == CANCELLED;
            case COMPLETED -> to == DELIVERED || to == CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
