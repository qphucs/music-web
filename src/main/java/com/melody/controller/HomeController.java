package com.melody.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.melody.model.Song;
import com.melody.model.User;
import com.melody.repository.SongRepository;
import com.melody.repository.UserRepository;

@Controller
public class HomeController {

    private final SongRepository songRepository;
    private final UserRepository userRepository;

    public HomeController(SongRepository songRepository, UserRepository userRepository) {
        this.songRepository = songRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(name = "q", required = false) String keyword,
            Model model,
            HttpSession session) {

        return renderSongPage(
                keyword,
                model,
                session,
                "home",
                "/",
                "Melody - Music Web",
                "Chào mừng đến với Melody",
                "Nghe những bài hát yêu thích của bạn.");
    }

    @GetMapping("/songs")
    public String songList(
            @RequestParam(name = "q", required = false) String keyword,
            Model model,
            HttpSession session) {

        return renderSongPage(
                keyword,
                model,
                session,
                "songs",
                "/songs",
                "Danh sách bài hát - Melody",
                "Tất cả bài hát",
                "Khám phá và thưởng thức danh sách nhạc trên Melody.");
    }

    @GetMapping("/favorites")
    public String favorites(
            @RequestParam(name = "q", required = false) String keyword,
            Model model,
            HttpSession session) {
        Long userId = getUserId(session);
        if (userId == null) {
            return "redirect:/auth/login";
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return "redirect:/auth/login";
        }

        List<Song> songs = user.getFavorites().stream().collect(Collectors.toList());
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (!normalizedKeyword.isEmpty()) {
            songs = songs.stream()
                    .filter(song -> song.getTitle().toLowerCase().contains(normalizedKeyword.toLowerCase()))
                    .collect(Collectors.toList());
        }

        markFavorites(songs, user);
        addUserContext(model, session);

        model.addAttribute("songs", songs);
        model.addAttribute("keyword", normalizedKeyword);
        model.addAttribute("hasSearch", !normalizedKeyword.isEmpty());
        model.addAttribute("activePage", "favorites");
        model.addAttribute("searchAction", "/favorites");
        model.addAttribute("browserTitle", "Bài hát yêu thích - Melody");
        model.addAttribute("heroTitle", "Danh sách yêu thích của bạn");
        model.addAttribute("heroDescription", "Nghe lại các bài hát mà bạn đã đánh dấu yêu thích.");

        return "index";
    }

    @PostMapping("/favorites/toggle/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleFavorite(
            @PathVariable("id") Long songId,
            HttpSession session) {
        Long userId = getUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Bạn cần đăng nhập để lưu yêu thích."));
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Tài khoản không hợp lệ."));
        }

        Song song = songRepository.findById(songId).orElse(null);
        if (song == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Bài hát không tồn tại."));
        }

        boolean added;
        if (user.getFavorites().contains(song)) {
            user.getFavorites().remove(song);
            added = false;
        } else {
            user.getFavorites().add(song);
            added = true;
        }

        userRepository.save(user);
        return ResponseEntity.ok(Map.of("favorite", added));
    }

    private String renderSongPage(
            String keyword,
            Model model,
            HttpSession session,
            String activePage,
            String searchAction,
            String browserTitle,
            String heroTitle,
            String heroDescription) {

        String normalizedKeyword =
                keyword == null ? "" : keyword.trim();

        List<Song> songs;

        if (!normalizedKeyword.isEmpty()) {
            songs = songRepository
                    .findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(
                            normalizedKeyword);
        } else {
            songs = songRepository.findAllByOrderByCreatedAtDesc();
        }

        User currentUser = getCurrentUser(session);
        if (currentUser != null) {
            markFavorites(songs, currentUser);
        }

        addUserContext(model, session);

        model.addAttribute("songs", songs);
        model.addAttribute("keyword", normalizedKeyword);
        model.addAttribute(
                "hasSearch",
                !normalizedKeyword.isEmpty());

        model.addAttribute("activePage", activePage);
        model.addAttribute("searchAction", searchAction);
        model.addAttribute("browserTitle", browserTitle);
        model.addAttribute("heroTitle", heroTitle);
        model.addAttribute(
                "heroDescription",
                heroDescription);

        return "index";
    }

    private User getCurrentUser(HttpSession session) {
        Long userId = getUserId(session);
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId).orElse(null);
    }

    private Long getUserId(HttpSession session) {
        if (session == null) {
            return null;
        }

        Object id = session.getAttribute("userId");
        if (id instanceof Long) {
            return (Long) id;
        }
        if (id instanceof Integer) {
            return ((Integer) id).longValue();
        }
        return null;
    }

    private void markFavorites(List<Song> songs, User user) {
        if (songs == null || user == null) {
            return;
        }

        user.getFavorites().stream()
                .map(Song::getId)
                .filter(id -> id != null)
                .forEach(favoriteId -> songs.stream()
                        .filter(song -> favoriteId.equals(song.getId()))
                        .findFirst()
                        .ifPresent(song -> song.setFavorite(true)));
    }

    private void addUserContext(Model model, HttpSession session) {
        Object username = session != null ? session.getAttribute("userName") : null;
        Object isAdmin = session != null ? session.getAttribute("isAdmin") : null;

        model.addAttribute("userName", username);
        model.addAttribute("loggedIn", username != null);
        model.addAttribute("isAdmin", Boolean.TRUE.equals(isAdmin));
    }
}