package com.nievierov.server.repository;

import com.nievierov.server.entity.AudioClip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AudioClipRepository extends JpaRepository<AudioClip, Long> {
    List<AudioClip> findAllByAudioTrackId(Long audioTrackId);
}
