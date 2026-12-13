package br.com.catalogoanimes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FavoriteAndTrackingApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldFavoriteTrackAndDeleteAnimeRelations() throws Exception {
        String genreResponse = mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Fantasia\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        long genreId = objectMapper.readTree(genreResponse).get("id").asLong();

        String animeResponse = mockMvc.perform(post("/api/animes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title":"Frieren",
                      "synopsis":"Uma maga acompanha uma nova jornada.",
                      "genreIds":[%d],
                      "episodes":28,
                      "releaseYear":2023,
                      "studio":"Madhouse",
                      "coverUrl":"https://example.com/frieren.jpg"
                    }
                    """.formatted(genreId)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        long animeId = objectMapper.readTree(animeResponse).get("id").asLong();

        mockMvc.perform(post("/api/animes/" + animeId + "/favorite"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/favorites"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.animeId == " + animeId + ")].animeId").exists());

        mockMvc.perform(post("/api/tracking/anime/" + animeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"WATCHING\",\"score\":null}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("WATCHING"));

        mockMvc.perform(put("/api/tracking/anime/" + animeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"COMPLETED\",\"score\":9}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"))
            .andExpect(jsonPath("$.score").value(9));

        mockMvc.perform(get("/api/tracking?status=COMPLETED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.animeId == " + animeId + ")].animeId").exists());

        mockMvc.perform(delete("/api/animes/" + animeId))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/favorites"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.animeId == " + animeId + ")]").doesNotExist());

        mockMvc.perform(get("/api/tracking"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.animeId == " + animeId + ")]").doesNotExist());
    }

    @Test
    void shouldRejectDuplicateTrackingAndInvalidScore() throws Exception {
        String genreResponse = mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Drama\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        long genreId = objectMapper.readTree(genreResponse).get("id").asLong();

        JsonNode anime = objectMapper.readTree(mockMvc.perform(post("/api/animes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title":"Clannad",
                      "synopsis":"A vida em uma escola.",
                      "genreIds":[%d],
                      "episodes":23,
                      "releaseYear":2007,
                      "studio":"Kyoto Animation",
                      "coverUrl":"https://example.com/clannad.jpg"
                    }
                    """.formatted(genreId)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString());
        long animeId = anime.get("id").asLong();

        mockMvc.perform(post("/api/tracking/anime/" + animeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"PLANNING\",\"score\":null}"))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/tracking/anime/" + animeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"WATCHING\",\"score\":null}"))
            .andExpect(status().isConflict());

        mockMvc.perform(put("/api/tracking/anime/" + animeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"COMPLETED\",\"score\":11}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.validationErrors.score").exists());
    }
}
