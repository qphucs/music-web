/**
 * Melody Music Player
 * Modern Spotify-style music player
 */

class MelodyPlayer {
  constructor() {
    // Audio elements
    this.audio = document.getElementById("audioPlayer");
    this.currentPlayingIndex = -1;
    this.songs = [];
    this.isPlaying = false;

    // DOM elements
    this.playPauseBtn = document.getElementById("playPauseButton");
    this.prevBtn = document.getElementById("previousButton");
    this.nextBtn = document.getElementById("nextButton");
    this.progressRange = document.getElementById("progressRange");
    this.volumeRange = document.getElementById("volumeRange");
    this.currentTimeEl = document.getElementById("currentTime");
    this.durationEl = document.getElementById("durationTime");
    this.playerTitle = document.getElementById("playerTitle");
    this.playerArtist = document.getElementById("playerArtist");
    this.playerCover = document.getElementById("playerCover");

    // Event listeners
    this.setupEventListeners();
    this.loadSongs();
    this.initializePlayerState();
  }

  setupEventListeners() {
    if (!this.playPauseBtn || !this.prevBtn || !this.nextBtn) return;

    // Play/Pause
    this.playPauseBtn.addEventListener("click", () => this.togglePlay());

    // Previous/Next
    this.prevBtn.addEventListener("click", () => this.previousSong());
    this.nextBtn.addEventListener("click", () => this.nextSong());

    // Progress bar
    this.progressRange.addEventListener("input", (e) => {
      const percent = Number(e.target.value || 0);
      if (Number.isFinite(this.audio.duration) && this.audio.duration > 0) {
        this.audio.currentTime = (percent / 100) * this.audio.duration;
      }
    });

    // Volume
    this.volumeRange.addEventListener("input", (e) => {
      const value = Number(e.target.value || 0);
      this.audio.volume = Math.min(1, Math.max(0, value / 100));
      this.audio.muted = this.audio.volume === 0;
      this.updateVolumeUI();
      this.updateVolumeStyle();
    });

    // Time updates
    this.audio.addEventListener("timeupdate", () => this.updateProgress());
    this.audio.addEventListener("loadedmetadata", () => {
      this.updateDuration();
      this.updateProgress();
    });
    this.audio.addEventListener("durationchange", () => {
      this.updateDuration();
      this.updateProgress();
    });
    this.audio.addEventListener("ended", () => this.nextSong());
    this.audio.addEventListener("play", () => {
      this.isPlaying = true;
      this.updatePlayButton();
    });
    this.audio.addEventListener("pause", () => {
      this.isPlaying = false;
      this.updatePlayButton();
    });
    this.audio.addEventListener("volumechange", () => this.updateVolumeUI());
    this.audio.addEventListener("canplay", () => this.updateDuration());

    // Song selection from cards
    document.addEventListener("click", (e) => {
      const playButton = e.target.closest(".play-button");
      if (playButton) {
        const songCard = playButton.closest(".song-item");
        if (!songCard) return;

        const index = Number(songCard.dataset.index);
        if (Number.isFinite(index)) {
          this.playSong(index);
        }
        return;
      }

      const favoriteButton = e.target.closest(".favorite-button");
      if (!favoriteButton) return;

      const songId = favoriteButton.dataset.songId;
      if (!songId) return;

      favoriteButton.disabled = true;
      fetch(`/favorites/toggle/${songId}`, {
        method: "POST",
        headers: {
          "X-Requested-With": "XMLHttpRequest",
          "Content-Type": "application/json",
        },
      })
        .then(async (response) => {
          if (!response.ok) {
            const body = await response.json().catch(() => ({}));
            const error = body.error || response.statusText;
            throw { status: response.status, message: error };
          }
          return response.json();
        })
        .then((data) => {
          const active = data.favorite === true;
          favoriteButton.classList.toggle("active", active);
          const label = favoriteButton.querySelector("span");
          if (label) {
            label.textContent = active ? "Đã yêu thích" : "Yêu thích";
          }
        })
        .catch((error) => {
          if (error && error.status === 401) {
            window.location.href = "/auth/login";
            return;
          }

          console.error("Favorite toggle failed:", error);
          alert(error.message || "Không thể lưu yêu thích. Vui lòng thử lại.");
        })
        .finally(() => {
          favoriteButton.disabled = false;
        });
    });
  }

  loadSongs() {
    const songCards = document.querySelectorAll(".song-item");
    this.songs = Array.from(songCards).map((card) => ({
      index: parseInt(card.getAttribute("data-index")),
      title: card.getAttribute("data-title"),
      artist: card.getAttribute("data-artist"),
      cover: card.getAttribute("data-cover"),
      audio: card.getAttribute("data-audio"),
    }));
  }

  playSong(index) {
    if (index >= 0 && index < this.songs.length) {
      this.currentPlayingIndex = index;
      const song = this.songs[index];

      if (!song.audio) {
        return;
      }

      this.audio.src = song.audio;
      this.playerTitle.textContent = song.title;
      this.playerArtist.textContent = song.artist;
      this.playerCover.src = song.cover || "/images/default-cover.svg";

      this.audio.load();
      this.audio.play().catch(() => {
        this.isPlaying = false;
        this.updatePlayButton();
      });
      this.isPlaying = true;
      this.updatePlayButton();

      this.updateActiveSong();
    }
  }

  togglePlay() {
    if (this.currentPlayingIndex === -1) {
      if (this.songs.length > 0) {
        this.playSong(0);
      }
      return;
    }

    if (this.audio.paused) {
      this.audio.play();
      this.isPlaying = true;
    } else {
      this.audio.pause();
      this.isPlaying = false;
    }

    this.updatePlayButton();
  }

  previousSong() {
    if (this.currentPlayingIndex > 0) {
      this.playSong(this.currentPlayingIndex - 1);
    } else if (this.currentPlayingIndex === 0 && this.songs.length > 0) {
      this.playSong(this.songs.length - 1);
    }
  }

  nextSong() {
    if (this.currentPlayingIndex < this.songs.length - 1) {
      this.playSong(this.currentPlayingIndex + 1);
    } else {
      this.playSong(0);
    }
  }

  updateProgress() {
    const duration = this.audio.duration;
    const currentTime = this.audio.currentTime;

    if (Number.isFinite(duration) && duration > 0) {
      const progress = (currentTime / duration) * 100;
      this.progressRange.value = progress;
      this.progressRange.max = 100;
      this.currentTimeEl.textContent = this.formatTime(currentTime);
      this.durationEl.textContent = this.formatTime(duration);
      this.updateProgressStyle();
    } else {
      this.progressRange.value = 0;
      this.currentTimeEl.textContent = this.formatTime(currentTime);
      this.durationEl.textContent = "0:00";
      this.updateProgressStyle();
    }
  }

  updateDuration() {
    this.durationEl.textContent = this.formatTime(this.audio.duration);
  }

  updatePlayButton() {
    if (this.playPauseBtn) {
      this.playPauseBtn.textContent = this.isPlaying ? "⏸" : "▶";
    }
  }

  updateVolumeUI() {
    if (!this.volumeRange) return;

    const volume = this.audio.muted ? 0 : this.audio.volume;
    const percent = Math.round(volume * 100);
    this.volumeRange.value = percent;

    const icon = this.volumeRange.parentElement?.querySelector(".volume-icon");
    if (icon) {
      icon.textContent = percent === 0 ? "🔈" : percent < 50 ? "🔉" : "🔊";
    }

    this.updateVolumeStyle();
  }

  updateVolumeStyle() {
    if (!this.volumeRange) return;

    const percent = Number(this.volumeRange.value || 0);
    this.volumeRange.style.background = `linear-gradient(90deg, var(--primary) 0%, var(--primary) ${percent}%, rgb(80 80 80) ${percent}%, rgb(80 80 80) 100%)`;
  }

  initializePlayerState() {
    this.audio.volume = 0.8;
    this.volumeRange.value = 80;
    this.updateVolumeUI();
    this.updateProgressStyle();
    this.updatePlayButton();
  }

  updateActiveSong() {
    document.querySelectorAll(".song-item").forEach((card, index) => {
      if (index === this.currentPlayingIndex) {
        card.classList.add("active");
      } else {
        card.classList.remove("active");
      }
    });
  }

  updateProgressStyle() {
    const percent = this.progressRange.value;
    this.progressRange.style.background = `linear-gradient(90deg, var(--primary) 0%, var(--primary) ${percent}%, rgb(80 80 80) ${percent}%, rgb(80 80 80) 100%)`;
  }

  formatTime(seconds) {
    if (!seconds || isNaN(seconds)) return "0:00";

    const mins = Math.floor(seconds / 60);
    const secs = Math.floor(seconds % 60);
    return `${mins}:${secs < 10 ? "0" : ""}${secs}`;
  }
}

// Initialize player when DOM is ready
document.addEventListener("DOMContentLoaded", () => {
  window.melodyPlayer = new MelodyPlayer();
});
