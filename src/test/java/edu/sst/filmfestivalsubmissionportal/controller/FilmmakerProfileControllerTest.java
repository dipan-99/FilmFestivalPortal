package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FilmmakerProfileController.class)
class FilmmakerProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FilmmakerProfileService filmmakerProfileService;

    @Test
    void createReturns201() throws Exception {
        FilmmakerProfileResponse response = new FilmmakerProfileResponse(
                1L,
                "Mira Sen",
                "mira@example.test",
                "Independent documentary filmmaker",
                List.of("documentary")
        );
        when(filmmakerProfileService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mira Sen",
                                  "email": "mira@example.test",
                                  "bio": "Independent documentary filmmaker",
                                  "genreTags": ["documentary"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mira Sen"))
                .andExpect(jsonPath("$.email").value("mira@example.test"))
                .andExpect(jsonPath("$.genreTags[0]").value("documentary"));
    }

    @Test
    void createReturns400OnInvalidInput() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "bio": "Bio",
                                  "genreTags": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturns409OnDuplicateEmail() throws Exception {
        when(filmmakerProfileService.create(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate email"));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mira Sen",
                                  "email": "mira@example.test",
                                  "bio": "Independent documentary filmmaker",
                                  "genreTags": ["documentary"]
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void findAllReturns200() throws Exception {
        when(filmmakerProfileService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void findByIdReturns404WhenMissing() throws Exception {
        when(filmmakerProfileService.findById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(get("/api/profiles/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceReturns200() throws Exception {
        FilmmakerProfileResponse response = new FilmmakerProfileResponse(
                1L,
                "Mira Sen",
                "mira@example.test",
                "Updated bio",
                List.of("documentary", "essay")
        );
        when(filmmakerProfileService.replace(eq(1L), any())).thenReturn(response);

        mockMvc.perform(put("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mira Sen",
                                  "email": "mira@example.test",
                                  "bio": "Updated bio",
                                  "genreTags": ["documentary", "essay"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Updated bio"));
    }

    @Test
    void patchReturns200() throws Exception {
        FilmmakerProfileResponse response = new FilmmakerProfileResponse(
                1L,
                "Mira Sen",
                "mira@example.test",
                "Patched bio",
                List.of("documentary")
        );
        when(filmmakerProfileService.patch(eq(1L), any())).thenReturn(response);

        mockMvc.perform(patch("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "Patched bio"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Patched bio"));
    }

    @Test
    void searchByTagReturns200() throws Exception {
        FilmmakerProfileResponse response = new FilmmakerProfileResponse(
                1L,
                "Mira Sen",
                "mira@example.test",
                "Independent documentary filmmaker",
                List.of("documentary")
        );
        when(filmmakerProfileService.searchByTag("DoCuMeNtArY")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/profiles/search").param("tag", "DoCuMeNtArY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Mira Sen"));
    }
}
