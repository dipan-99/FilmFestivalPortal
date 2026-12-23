package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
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

@WebMvcTest(FilmEntryController.class)
class FilmEntryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FilmEntryService filmEntryService;

    @Test
    void createReturns201() throws Exception {
        FilmEntryResponse response = new FilmEntryResponse(
                10L,
                "Night Market",
                "Short documentary about an evening market",
                List.of("short-film"),
                1L,
                "Mira Sen"
        );
        when(filmEntryService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Night Market",
                                  "synopsis": "Short documentary about an evening market",
                                  "tags": ["short-film"],
                                  "filmmakerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Night Market"))
                .andExpect(jsonPath("$.filmmakerId").value(1));
    }

    @Test
    void createReturns404WhenOwnerMissing() throws Exception {
        when(filmEntryService.create(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Night Market",
                                  "synopsis": "Short documentary about an evening market",
                                  "tags": ["short-film"],
                                  "filmmakerId": 999
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void findAllReturns200() throws Exception {
        when(filmEntryService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void findByIdReturns200() throws Exception {
        FilmEntryResponse response = new FilmEntryResponse(
                10L,
                "Night Market",
                "Short documentary about an evening market",
                List.of("short-film"),
                1L,
                "Mira Sen"
        );
        when(filmEntryService.findById(10L)).thenReturn(response);

        mockMvc.perform(get("/api/listings/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Night Market"));
    }

    @Test
    void replaceReturns200() throws Exception {
        FilmEntryResponse response = new FilmEntryResponse(
                10L,
                "Night Market (Cut 2)",
                "Updated synopsis",
                List.of("short-film", "documentary"),
                1L,
                "Mira Sen"
        );
        when(filmEntryService.replace(eq(10L), any())).thenReturn(response);

        mockMvc.perform(put("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Night Market (Cut 2)",
                                  "synopsis": "Updated synopsis",
                                  "tags": ["short-film", "documentary"],
                                  "filmmakerId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Night Market (Cut 2)"));
    }

    @Test
    void patchReturns200() throws Exception {
        FilmEntryResponse response = new FilmEntryResponse(
                10L,
                "Night Market",
                "Patched synopsis",
                List.of("short-film"),
                1L,
                "Mira Sen"
        );
        when(filmEntryService.patch(eq(10L), any())).thenReturn(response);

        mockMvc.perform(patch("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "synopsis": "Patched synopsis"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.synopsis").value("Patched synopsis"));
    }

    @Test
    void searchByTagReturns200() throws Exception {
        FilmEntryResponse response = new FilmEntryResponse(
                10L,
                "Night Market",
                "Short documentary about an evening market",
                List.of("short-film"),
                1L,
                "Mira Sen"
        );
        when(filmEntryService.searchByTag("SHORT-FILM")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/listings/search").param("tag", "SHORT-FILM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Night Market"));
    }

    @Test
    void findByOwnerIdReturns200() throws Exception {
        FilmEntryResponse response = new FilmEntryResponse(
                10L,
                "Night Market",
                "Short documentary about an evening market",
                List.of("short-film"),
                1L,
                "Mira Sen"
        );
        when(filmEntryService.findByOwnerId(1L)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].filmmakerId").value(1));
    }

    @Test
    void findByOwnerIdReturns404WhenOwnerMissing() throws Exception {
        when(filmEntryService.findByOwnerId(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));

        mockMvc.perform(get("/api/listings/by-owner/999"))
                .andExpect(status().isNotFound());
    }
}
