package com.nievierov.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AudioTrackDto(
        Long id,
        Double volume,
        Boolean isMuted,
        UUID projectId
) {
}
