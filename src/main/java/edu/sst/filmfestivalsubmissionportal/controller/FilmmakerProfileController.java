package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class FilmmakerProfileController {

    private final FilmmakerProfileService filmmakerProfileService;

    @PostMapping
    public ResponseEntity<FilmmakerProfileResponse> create(
            @Valid @RequestBody FilmmakerProfileCreateRequest request
    ) {
        FilmmakerProfileResponse created = filmmakerProfileService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<FilmmakerProfileResponse> findAll() {
        return filmmakerProfileService.findAll();
    }

    @GetMapping("/{id}")
    public FilmmakerProfileResponse findById(@PathVariable Long id) {
        return filmmakerProfileService.findById(id);
    }

    @PutMapping("/{id}")
    public FilmmakerProfileResponse replace(
            @PathVariable Long id,
            @Valid @RequestBody FilmmakerProfileReplaceRequest request
    ) {
        return filmmakerProfileService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmmakerProfileResponse patch(
            @PathVariable Long id,
            @Valid @RequestBody FilmmakerProfilePatchRequest request
    ) {
        return filmmakerProfileService.patch(id, request);
    }

    @GetMapping("/search")
    public List<FilmmakerProfileResponse> searchByTag(@RequestParam String tag) {
        return filmmakerProfileService.searchByTag(tag);
    }
}
