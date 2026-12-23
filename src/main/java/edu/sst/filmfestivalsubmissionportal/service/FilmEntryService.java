package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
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
public class FilmEntryService {

    private final FilmEntryRepository filmEntryRepository;
    private final FilmmakerProfileRepository filmmakerProfileRepository;

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        FilmmakerProfile owner = getOwnerOrThrow(request.filmmakerId());

        FilmEntry entry = new FilmEntry();
        entry.setTitle(request.title().trim());
        entry.setSynopsis(request.synopsis().trim());
        entry.setTags(normalizeTags(request.tags()));
        entry.setOwner(owner);

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findAll() {
        return filmEntryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        FilmEntry entry = getEntryOrThrow(id);
        return toResponse(entry);
    }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        FilmEntry entry = getEntryOrThrow(id);
        FilmmakerProfile owner = getOwnerOrThrow(request.filmmakerId());

        entry.setTitle(request.title().trim());
        entry.setSynopsis(request.synopsis().trim());
        entry.setTags(normalizeTags(request.tags()));
        entry.setOwner(owner);

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        FilmEntry entry = getEntryOrThrow(id);

        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be blank");
            }
            entry.setTitle(request.title().trim());
        }

        if (request.synopsis() != null) {
            if (request.synopsis().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Synopsis cannot be blank");
            }
            entry.setSynopsis(request.synopsis().trim());
        }

        if (request.tags() != null) {
            entry.setTags(normalizeTags(request.tags()));
        }

        if (request.filmmakerId() != null) {
            FilmmakerProfile owner = getOwnerOrThrow(request.filmmakerId());
            entry.setOwner(owner);
        }

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search tag cannot be blank");
        }
        return filmEntryRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        if (!filmmakerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Filmmaker profile not found: " + ownerId
            );
        }
        return filmEntryRepository.findByOwner_Id(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmEntry getEntryOrThrow(Long id) {
        return filmEntryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Film entry not found: " + id
                ));
    }

    private FilmmakerProfile getOwnerOrThrow(Long filmmakerId) {
        return filmmakerProfileRepository.findById(filmmakerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Filmmaker profile not found: " + filmmakerId
                ));
    }

    private Set<String> normalizeTags(List<String> rawTags) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : rawTags) {
            if (tag == null || tag.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag cannot be blank");
            }
            normalized.add(tag.trim());
        }
        return normalized;
    }

    private FilmEntryResponse toResponse(FilmEntry entry) {
        FilmmakerProfile owner = entry.getOwner();
        return new FilmEntryResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getSynopsis(),
                List.copyOf(entry.getTags()),
                owner.getId(),
                owner.getName()
        );
    }
}
