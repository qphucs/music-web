package com.melody.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.melody.model.Song;

public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findAllByOrderByCreatedAtDesc();

    List<Song> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);
}