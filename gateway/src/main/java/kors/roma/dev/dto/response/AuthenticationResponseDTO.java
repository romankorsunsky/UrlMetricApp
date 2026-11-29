package kors.roma.dev.dto.response;


public record AuthenticationResponseDTO(
    boolean authSucceeded,
    String token
) { }
