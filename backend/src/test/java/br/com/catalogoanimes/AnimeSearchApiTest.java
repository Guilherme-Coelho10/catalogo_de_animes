package br.com.catalogoanimes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AnimeSearchApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCombineSearchFilters() throws Exception {
        long actionGenreId = createGenre("Ação");
        long comedyGenreId = createGenre("Comédia");

        long watchedId = createAnime(
            "Attack on Titan",
            actionGenreId,
            25,
            2013,
            "Wit Studio"
        );
        createAnime(
            "One Punch Man",
            actionGenreId,
            12,
            2015,
            "Madhouse"
        );
        createAnime(
            "Konosuba",
            comedyGenreId,
            10,
            2016,
            "Studio Deen"
        );

        mockMvc.perform(post("/api/animes/" + watchedId + "/favorite"))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/tracking/anime/" + watchedId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"COMPLETED\",\"score\":10}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/animes")
                .param("title", "titan")
                .param("genreId", String.valueOf(actionGenreId))
                .param("releaseYear", "2013")
                .param("studio", "wit")
                .param("episodes", "25")
                .param("status", "COMPLETED")
                .param("favorite", "true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].title").value("Attack on Titan"));

        mockMvc.perform(get("/api/animes")
                .param("genreId", String.valueOf(actionGenreId))
                .param("favorite", "false"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].title").value("One Punch Man"));
    }

    private long createGenre(String name) throws Exception {
        String response = mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name.replace("\"", "\\\"") + "\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private long createAnime(
        String title,
        long genreId,
        int episodes,
        int releaseYear,
        String studio
    ) throws Exception {
        String request = """
            {
              "title":"%s",
              "synopsis":"Sinopse de %s.",
              "genreIds":[%d],
              "episodes":%d,
              "releaseYear":%d,
              "studio":"%s",
              "coverUrl":"https://example.com/%s.jpg"
            }
            """.formatted(
            title,
            title,
            genreId,
            episodes,
            releaseYear,
            studio,
            title.toLowerCase().replace(" ", "-")
        );

        JsonNode response = objectMapper.readTree(mockMvc.perform(post("/api/animes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString());
        return response.get("id").asLong();
    }
}
