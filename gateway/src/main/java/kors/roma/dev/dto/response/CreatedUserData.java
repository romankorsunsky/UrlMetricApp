package kors.roma.dev.dto.response;

import java.time.Instant;

/**
 * CreatedUserData
 */
public record CreatedUserData(
    String userId,
    Instant createdAt
) {}
