package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record FilmmakerProfilePatchRequest(
        String name,
        @Email(message = "Email must be valid")
        String email,
        String bio,
        List<@NotBlank(message = "Genre tag cannot be blank") String> genreTags
) {
}
