package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record FilmEntryPatchRequest(
        String title,
        String synopsis,
        List<@NotBlank(message = "Tag cannot be blank") String> tags,
        Long filmmakerId
) {
}
