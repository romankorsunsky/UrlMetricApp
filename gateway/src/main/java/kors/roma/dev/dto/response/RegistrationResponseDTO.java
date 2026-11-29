package kors.roma.dev.dto.response;

public record RegistrationResponseDTO(
    boolean createdUser,
    CreatedUserData userCreated
) {}