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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AnimeApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateListAndDeleteAnime() throws Exception {
        String genreResponse = mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Aventura"}
                    """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        JsonNode genre = objectMapper.readTree(genreResponse);

        String animeResponse = mockMvc.perform(post("/api/animes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title":"Fullmetal Alchemist",
                      "synopsis":"Dois irmãos procuram a Pedra Filosofal.",
                      "genreIds":[%d],
                      "episodes":64,
                      "releaseYear":2009,
                      "studio":"Bones",
                      "coverUrl":"https://example.com/fullmetal.jpg"
                    }
                    """.formatted(genre.get("id").asLong())))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Fullmetal Alchemist"))
            .andReturn()
            .getResponse()
            .getContentAsString();

        long animeId = objectMapper.readTree(animeResponse).get("id").asLong();

        mockMvc.perform(get("/api/animes/" + animeId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.episodes").value(64));

        mockMvc.perform(delete("/api/animes/" + animeId))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/animes/" + animeId))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidAnime() throws Exception {
        mockMvc.perform(post("/api/animes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title":"",
                      "synopsis":"",
                      "genreIds":[],
                      "episodes":0,
                      "releaseYear":1800,
                      "studio":"",
                      "coverUrl":""
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.validationErrors.title").exists());
    }
}
