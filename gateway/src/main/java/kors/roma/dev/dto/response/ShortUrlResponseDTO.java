package kors.roma.dev.dto.response;

import java.util.ArrayList;

public record ShortUrlResponseDTO (
    ArrayList<String> urlList
){};
