package com.nievierov.client.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;
import com.nievierov.client.dto.ProjectDto;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class AudioApiService {
    private static final String BASE_URL = "http://localhost:8080/app/v1";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    // ==================== PROJECTS ====================

    public CompletableFuture<ProjectDto> createProject(String name, String folderPath, int sampleRate) {
        Map<String, Object> payload = Map.of(
                "name", name,
                "folderPath", folderPath.replace("\\", "/"),
                "sampleRate", sampleRate
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/projects"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(toJson(payload)))
                .build();

        return sendAsync(request, ProjectDto.class);
    }

    public CompletableFuture<List<ProjectDto>> getAllProjects() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/projects"))
                .GET()
                .build();

        return sendAsyncList(request, new TypeReference<>() {});
    }

    public CompletableFuture<ProjectDto> updateProject(UUID projectId, ProjectDto projectDto) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/projects/" + projectId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(toJson(projectDto)))
                .build();

        return sendAsync(request, ProjectDto.class);
    }

    public CompletableFuture<Void> deleteProject(UUID projectId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/projects/" + projectId))
                .DELETE()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(this::validateStatus);
    }

    // ==================== TRACKS ====================

    public CompletableFuture<AudioTrackDto> createTrack(UUID projectId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/tracks?projectId=" + projectId))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        return sendAsync(request, AudioTrackDto.class);
    }

    public CompletableFuture<List<AudioTrackDto>> getAllTracks(UUID projectId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/tracks?projectId=" + projectId))
                .GET()
                .build();

        return sendAsyncList(request, new TypeReference<>() {});
    }

    public CompletableFuture<AudioTrackDto> updateTrack(Long trackId, AudioTrackDto trackDto) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/tracks/" + trackId))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(toJson(trackDto)))
                .build();

        return sendAsync(request, AudioTrackDto.class);
    }

    public CompletableFuture<Void> deleteTrack(Long trackId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/tracks/" + trackId))
                .DELETE()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(this::validateStatus);
    }

    // ==================== CLIPS ====================

    public CompletableFuture<AudioClipDto> createClip(Long trackId, String filePath, long durationMs) {
        Map<String, Object> payload = Map.of(
                "sourceFilePath", filePath.replace("\\", "/"),
                "durationMs", durationMs,
                "trackId", trackId
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/clips?trackId=" + trackId))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(toJson(payload)))
                .build();

        return sendAsync(request, AudioClipDto.class);
    }

    public CompletableFuture<List<AudioClipDto>> getClipsByTrack(Long trackId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/clips?trackId=" + trackId))
                .GET()
                .build();

        return sendAsyncList(request, new TypeReference<>() {});
    }

    public CompletableFuture<AudioClipDto> updateClip(Long clipId, AudioClipDto clipDto) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/clips/" + clipId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(toJson(clipDto)))
                .build();

        return sendAsync(request, AudioClipDto.class);
    }

    public CompletableFuture<Void> deleteClip(Long clipId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/clips/" + clipId))
                .DELETE()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(this::validateStatus);
    }

    // ==================== HELPERS ====================

    private <T> CompletableFuture<T> sendAsync(HttpRequest request, Class<T> responseType) {
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    validateStatus(response);
                    return fromJson(response.body(), responseType);
                });
    }

    private <T> CompletableFuture<List<T>> sendAsyncList(HttpRequest request, TypeReference<List<T>> typeRef) {
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    validateStatus(response);
                    return fromJsonList(response.body(), typeRef);
                });
    }

    private void validateStatus(HttpResponse<String> response) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": " + response.body());
        }
    }

    private String toJson(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Помилка серіалізації JSON", e);
        }
    }

    private <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Помилка парсингу JSON у " + clazz.getSimpleName(), e);
        }
    }

    private <T> List<T> fromJsonList(String json, TypeReference<List<T>> typeRef) {
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Помилка парсингу списку JSON", e);
        }
    }
}