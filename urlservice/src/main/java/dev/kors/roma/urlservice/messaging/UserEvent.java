package dev.kors.roma.urlservice.messaging;

public record UserEvent(
    String id,
    String usernname,
    String firstName,
    String lastName,
    String email,
    String eventDesc) {}