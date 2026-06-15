package com.smartestate.common;

public enum ErrorCode {
    UNAUTHORIZED("UserRole[unknown] auth failed: token missing"),
    FORBIDDEN("UserRole[%s] permission denied: permission_code=%s"),
    USER_NOT_FOUND("User[id=%s] lookup failed: current role=%s"),
    REPAIR_NOT_FOUND("Repair[id=%s] lookup failed: current role=%s"),
    REPAIR_STATUS_INVALID("Repair[status=%s] update failed: current role=%s"),
    REPAIR_HANDLER_INVALID("Repair[id=%s] assign failed: staff not found, current role=%s"),
    PAYMENT_NOT_FOUND("Payment[id=%s] lookup failed: current role=%s"),
    PAYMENT_ALREADY_PAID("Payment[id=%s] pay failed: status already paid, current role=%s"),
    ANNOUNCEMENT_NOT_FOUND("Announcement[id=%s] lookup failed: current role=%s"),
    EVENT_NOT_FOUND("Event[id=%s] lookup failed: current role=%s"),
    EVENT_NOT_EVENT("Announcement[id=%s] is not an event: current role=%s"),
    EVENT_REGISTRATION_CLOSED("Event[id=%s] registration is closed: current role=%s"),
    EVENT_FULL("Event[id=%s] is full: current role=%s"),
    EVENT_ALREADY_REGISTERED("Event[id=%s] already registered: current role=%s"),
    EVENT_NOT_REGISTERED("Event[id=%s] not registered: current role=%s"),
    EVENT_PARTICIPANTS_INVALID("Event[id=%s] register failed: participants must be at least 1, current role=%s"),
    RATE_LIMITED("Request[ip=%s] limited: current role=%s"),
    SERVER_ERROR("SmartEstate server error: entity=%s field=%s current role=%s");

    private final String template;

    ErrorCode(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}
