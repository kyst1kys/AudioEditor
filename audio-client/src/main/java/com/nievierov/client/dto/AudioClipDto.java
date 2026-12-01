package com.nievierov.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AudioClipDto(
        Long id,
        String sourceFilePath,
        Long startTimeMs,
        Long durationMs,
        Long startOffsetMs,
        Long trackId
) {
}
