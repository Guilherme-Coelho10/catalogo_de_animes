package br.com.catalogoanimes.service;

import br.com.catalogoanimes.exception.BusinessRuleException;
import br.com.catalogoanimes.exception.FileStorageException;
import br.com.catalogoanimes.exception.InvalidImageException;
import br.com.catalogoanimes.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

@Service
public class CoverStorageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final long MAX_IMAGE_PIXELS = 12_000_000;
    private static final String COVER_URL_PREFIX = "/api/covers/";

    private final Path uploadDirectory;

    public CoverStorageService(@Value("${app.upload.dir:uploads/anime-covers}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        String extension = validateAndGetExtension(file);
        String filename = UUID.randomUUID() + "." + extension;
        Path destination = uploadDirectory.resolve(filename).normalize();
        if (!destination.startsWith(uploadDirectory)) {
            throw new BusinessRuleException("Nome de arquivo inválido");
        }

        try {
            Files.createDirectories(uploadDirectory);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, destination);
            }
        } catch (IOException exception) {
            throw new FileStorageException("Não foi possível salvar a imagem da capa", exception);
        }
        return COVER_URL_PREFIX + filename;
    }

    public Path resolve(String filename) {
        if (filename == null || !filename.matches("[a-f0-9-]{36}\\.(jpg|png|gif)")) {
            throw new BusinessRuleException("Arquivo de capa inválido");
        }
        Path image = uploadDirectory.resolve(filename).normalize();
        if (!image.startsWith(uploadDirectory)) {
            throw new BusinessRuleException("Arquivo de capa inválido");
        }
        if (!Files.isRegularFile(image)) {
            throw new ResourceNotFoundException("Imagem de capa não encontrada");
        }
        return image;
    }

    public void delete(String coverUrl) {
        if (coverUrl == null || !coverUrl.startsWith(COVER_URL_PREFIX)) {
            return;
        }
        String filename = coverUrl.substring(COVER_URL_PREFIX.length());
        if (!filename.matches("[a-f0-9-]{36}\\.(jpg|png|gif)")) {
            throw new BusinessRuleException("Arquivo de capa inválido");
        }
        Path image = uploadDirectory.resolve(filename).normalize();
        if (!image.startsWith(uploadDirectory)) {
            throw new BusinessRuleException("Arquivo de capa inválido");
        }
        try {
            Files.deleteIfExists(image);
        } catch (IOException exception) {
            throw new FileStorageException("Não foi possível remover a imagem da capa", exception);
        }
    }

    private String validateAndGetExtension(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("Selecione uma imagem para a capa");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidImageException("A imagem deve ter no máximo 5 MB");
        }

        try (InputStream input = file.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) {
                throw new InvalidImageException("O arquivo selecionado não é uma imagem válida");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new InvalidImageException("Formato não suportado. Use JPG, PNG ou GIF");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (!format.equals("jpeg") && !format.equals("jpg")
                    && !format.equals("png") && !format.equals("gif")) {
                    throw new InvalidImageException("Formato não suportado. Use JPG, PNG ou GIF");
                }
                if ((long) width * height > MAX_IMAGE_PIXELS) {
                    throw new InvalidImageException("A resolução máxima permitida é de 12 megapixels");
                }
                if (reader.read(0) == null) {
                    throw new InvalidImageException("O arquivo selecionado não é uma imagem válida");
                }
                return format.equals("jpeg") ? "jpg" : format;
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new InvalidImageException("Não foi possível ler a imagem selecionada", exception);
        }
    }
}
