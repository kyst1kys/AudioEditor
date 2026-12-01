package com.nievierov.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectDto(
        UUID id,
        String name,
        String folderPath,
        Integer sampleRate,
        LocalDateTime createdAt
) {
    @Override
    public String toString() {
        return name + " (" + sampleRate + " Hz)";
    }
}
