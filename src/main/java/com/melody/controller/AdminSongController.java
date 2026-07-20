package com.melody.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.melody.model.Song;
import com.melody.repository.SongRepository;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/songs")
public class AdminSongController {

    private final SongRepository songRepository;

    public AdminSongController(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    @GetMapping
    public String listSongs(HttpSession session, Model model) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth/login";
        }

        model.addAttribute(
                "songs",
                songRepository.findAllByOrderByCreatedAtDesc());

        return "admin/song-list";
    }

    @GetMapping("/new")
    public String showCreateForm(HttpSession session, Model model) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth/login";
        }

        model.addAttribute("song", new Song());
        model.addAttribute("isEdit", false);

        return "admin/song-form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            HttpSession session,
            @PathVariable Long id,
            Model model) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth/login";
        }

        Song song = findSongById(id);

        model.addAttribute("song", song);
        model.addAttribute("isEdit", true);

        return "admin/song-form";
    }

    @PostMapping("/save")
    public String saveSong(
            HttpSession session,
            @Valid @ModelAttribute("song") Song formSong,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth/login";
        }

        boolean isEdit = formSong.getId() != null;

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", isEdit);
            return "admin/song-form";
        }

        if (isEdit) {
            Song existingSong = findSongById(formSong.getId());

            existingSong.setTitle(formSong.getTitle().trim());
            existingSong.setArtist(formSong.getArtist().trim());
            existingSong.setAlbum(normalize(formSong.getAlbum()));
            existingSong.setGenre(normalize(formSong.getGenre()));
            existingSong.setCoverImageUrl(
                    normalize(formSong.getCoverImageUrl()));
            existingSong.setAudioUrl(formSong.getAudioUrl().trim());

            songRepository.save(existingSong);

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Cập nhật bài hát thành công.");
        } else {
            formSong.setTitle(formSong.getTitle().trim());
            formSong.setArtist(formSong.getArtist().trim());
            formSong.setAlbum(normalize(formSong.getAlbum()));
            formSong.setGenre(normalize(formSong.getGenre()));
            formSong.setCoverImageUrl(
                    normalize(formSong.getCoverImageUrl()));
            formSong.setAudioUrl(formSong.getAudioUrl().trim());

            songRepository.save(formSong);

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Thêm bài hát thành công.");
        }

        redirectAttributes.addFlashAttribute(
                "messageType",
                "success");

        return "redirect:/admin/songs";
    }

    @PostMapping("/{id}/delete")
    public String deleteSong(
            HttpSession session,
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth/login";
        }

        Song song = findSongById(id);
        songRepository.delete(song);

        redirectAttributes.addFlashAttribute(
                "message",
                "Xóa bài hát thành công.");

        redirectAttributes.addFlashAttribute(
                "messageType",
                "success");

        return "redirect:/admin/songs";
    }

    private Song findSongById(Long id) {
        return songRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy bài hát có ID: " + id));
    }

    private boolean isAuthenticated(HttpSession session) {
        return session != null && Boolean.TRUE.equals(session.getAttribute("AUTHENTICATED"));
    }

    private String normalize(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }
}