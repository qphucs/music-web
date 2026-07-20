package com.melody.model;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "songs")
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên bài hát không được để trống")
    @Size(max = 255, message = "Tên bài hát không được vượt quá 255 ký tự")
    @Column(nullable = false, length = 255)
    private String title;

    @NotBlank(message = "Tên ca sĩ không được để trống")
    @Size(max = 255, message = "Tên ca sĩ không được vượt quá 255 ký tự")
    @Column(nullable = false, length = 255)
    private String artist;

    @Size(max = 255, message = "Tên album không được vượt quá 255 ký tự")
    @Column(length = 255)
    private String album;

    @Size(max = 100, message = "Thể loại không được vượt quá 100 ký tự")
    @Column(length = 100)
    private String genre;

    @Size(max = 500, message = "Đường dẫn ảnh không được vượt quá 500 ký tự")
    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @NotBlank(message = "Đường dẫn file MP3 không được để trống")
    @Size(max = 500, message = "Đường dẫn MP3 không được vượt quá 500 ký tự")
    @Column(name = "audio_url", nullable = false, length = 500)
    private String audioUrl;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Transient
    private boolean favorite;

    public Song() {
    }

    public Song(
            String title,
            String artist,
            String album,
            String genre,
            String coverImageUrl,
            String audioUrl) {
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.genre = genre;
        this.coverImageUrl = coverImageUrl;
        this.audioUrl = audioUrl;
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Song song)) return false;
        return Objects.equals(id, song.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}