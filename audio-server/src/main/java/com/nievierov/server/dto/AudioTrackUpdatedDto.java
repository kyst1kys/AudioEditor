package com.nievierov.server.dto;

public record AudioTrackUpdatedDto(
        Double volume,
        Boolean isMuted
) {
}
