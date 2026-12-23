package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FilmmakerProfileService {

    private final FilmmakerProfileRepository filmmakerProfileRepository;

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        String email = request.email().trim();
        ensureEmailAvailable(email, null);

        FilmmakerProfile profile = new FilmmakerProfile();
        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.setGenreTags(normalizeTags(request.genreTags()));

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> findAll() {
        return filmmakerProfileRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        FilmmakerProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile profile = getProfileOrThrow(id);
        String email = request.email().trim();
        ensureEmailAvailable(email, id);

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.setGenreTags(normalizeTags(request.genreTags()));

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        FilmmakerProfile profile = getProfileOrThrow(id);

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name cannot be blank");
            }
            profile.setName(request.name().trim());
        }

        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");
            }
            String email = request.email().trim();
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }

        if (request.bio() != null) {
            if (request.bio().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bio cannot be blank");
            }
            profile.setBio(request.bio().trim());
        }

        if (request.genreTags() != null) {
            profile.setGenreTags(normalizeTags(request.genreTags()));
        }

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search tag cannot be blank");
        }
        return filmmakerProfileRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmmakerProfile getProfileOrThrow(Long id) {
        return filmmakerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Filmmaker profile not found: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        filmmakerProfileRepository.findByEmailIgnoreCase(email)
                .ifPresent(existing -> {
                    if (currentId == null || !existing.getId().equals(currentId)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Contact email already exists: " + email
                        );
                    }
                });
    }

    private Set<String> normalizeTags(List<String> rawTags) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : rawTags) {
            if (tag == null || tag.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Genre tag cannot be blank");
            }
            normalized.add(tag.trim());
        }
        return normalized;
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                List.copyOf(profile.getGenreTags())
        );
    }
}
