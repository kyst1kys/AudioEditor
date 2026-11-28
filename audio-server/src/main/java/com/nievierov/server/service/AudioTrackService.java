package com.nievierov.server.service;

import com.nievierov.server.dto.AudioTrackUpdatedDto;
import com.nievierov.server.entity.AudioTrack;
import com.nievierov.server.mapper.AudioTrackMapper;
import com.nievierov.server.repository.AudioTrackRepository;
import com.nievierov.server.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AudioTrackService {
    private final AudioTrackRepository audioTrackRepository;
    private final ProjectRepository projectRepository;
    private final AudioTrackMapper audioTrackMapper;

    public AudioTrack getAudioTrackById(Long id) {
        return audioTrackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AudioTrack Not Found"));
    }

    public List<AudioTrack> getAllAudioTracks(UUID projectId) {
        return audioTrackRepository.findAllByProjectId(projectId);
    }

    public AudioTrack addAudioTrack(UUID projectId) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project Not Found"));
        var audioTrack = new AudioTrack(project);

        return audioTrackRepository.save(audioTrack);
    }

    public AudioTrack updateAudioTrack(Long id, AudioTrackUpdatedDto updatedDto) {
        AudioTrack audioTrack = getAudioTrackById(id);

        audioTrackMapper.updateEntityFromDto(updatedDto, audioTrack);

        return audioTrackRepository.save(audioTrack);
    }

    public void deleteAudioTrackById(Long id) {
        audioTrackRepository.deleteById(id);
    }
}
