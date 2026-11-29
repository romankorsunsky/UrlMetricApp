package kors.roma.dev.dto.response;

import java.util.Hashtable;

public record QrImagesResponseDTO(
    Hashtable<String,byte[]> imageBytes
) {}
