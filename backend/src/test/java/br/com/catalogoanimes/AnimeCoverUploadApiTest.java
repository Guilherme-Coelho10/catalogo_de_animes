package br.com.catalogoanimes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AnimeCoverUploadApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldUploadServeReplaceAndDeleteAnimeCover() throws Exception {
        String genreJson = mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Capa upload test\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        long genreId = objectMapper.readTree(genreJson).get("id").asLong();

        JsonNode created = uploadAnime(genreId, "Capa upload test", imageFile("cover.png", "png"));
        long animeId = created.get("id").asLong();
        String originalCoverUrl = created.get("coverUrl").asText();

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get(originalCoverUrl))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.IMAGE_PNG));

        MockMultipartFile updatedAnimePart = animePart(genreId, "Capa atualizada");
        MockMultipartFile replacementCover = imageFile("replacement.gif", "gif");
        var update = multipart("/api/animes/" + animeId)
            .file(updatedAnimePart)
            .file(replacementCover)
            .with(request -> {
                request.setMethod("PUT");
                return request;
            });

        String updatedJson = mockMvc.perform(update)
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        String replacementUrl = objectMapper.readTree(updatedJson).get("coverUrl").asText();

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get(replacementUrl))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.IMAGE_GIF));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get(originalCoverUrl))
            .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/animes/" + animeId))
            .andExpect(status().isNoContent());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get(replacementUrl))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectFilesThatAreNotSupportedImages() throws Exception {
        MockMultipartFile invalidCover = new MockMultipartFile(
            "cover",
            "not-an-image.txt",
            MediaType.TEXT_PLAIN_VALUE,
            "not an image".getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/animes")
                .file(animePart(1, "Invalid image"))
                .file(invalidCover))
            .andExpect(status().isBadRequest());
    }

    private JsonNode uploadAnime(long genreId, String title, MockMultipartFile cover) throws Exception {
        String response = mockMvc.perform(multipart("/api/animes")
                .file(animePart(genreId, title))
                .file(cover))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        return objectMapper.readTree(response);
    }

    private MockMultipartFile animePart(long genreId, String title) {
        String animeJson = """
            {
              "title":"%s",
              "synopsis":"Teste de upload de capa.",
              "genreIds":[%d],
              "episodes":12,
              "releaseYear":2024,
              "studio":"Estúdio de teste"
            }
            """.formatted(title, genreId);
        return new MockMultipartFile(
            "anime",
            "anime.json",
            MediaType.APPLICATION_JSON_VALUE,
            animeJson.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    private MockMultipartFile imageFile(String filename, String format) throws Exception {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, format, output);
        String contentType = format.equals("gif") ? "image/gif" : "image/png";
        return new MockMultipartFile("cover", filename, contentType, output.toByteArray());
    }
}
