package com.tmb.coworking.room;

import com.tmb.coworking.exceptions.BadRequestException;
import com.tmb.coworking.exceptions.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@Slf4j
public class ImageStorageService {
    private static final String PREFIX = "/uploads/rooms/";
    private static final Set<String> FORMATS = Set.of("jpeg", "png", "webp");
    private static final Pattern FILE = Pattern.compile("[a-f0-9-]{36}\\.(?:jpg|jpeg|png|webp)", Pattern.CASE_INSENSITIVE);
    private final Path directory;

    public ImageStorageService(@Value("${app.room-images}") Path directory) {
        this.directory = directory;
    }

    public String saveImage(MultipartFile image) {
        if (image == null || image.isEmpty()) throw new BadRequestException("Une image est obligatoire.");
        BufferedImage pixels = decode(image);
        String format = pixels.getColorModel().hasAlpha() ? "png" : "jpg";
        String name = UUID.randomUUID() + "." + format;
        try {
            Files.createDirectories(directory);
            // Réencoder seulement les pixels pour ne conserver ni nom ni métadonnées du fichier reçu.
            try (var output = Files.newOutputStream(directory.resolve(name))) {
                if (!ImageIO.write(pixels, format, output)) throw new IOException("Format non pris en charge.");
            }
            return PREFIX + name;
        } catch (IOException ex) {
            deleteImage(PREFIX + name);
            throw new UncheckedIOException(ex);
        }
    }

    private BufferedImage decode(MultipartFile image) {
        try (var input = image.getInputStream(); ImageInputStream stream = ImageIO.createImageInputStream(input)) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw invalidImage();
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream);
                if (!FORMATS.contains(reader.getFormatName().toLowerCase(Locale.ROOT))) throw invalidImage();
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 12_000_000) {
                    throw new BadRequestException("L’image dépasse 12 mégapixels.");
                }
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw invalidImage();
        }
    }

    private BadRequestException invalidImage() {
        return new BadRequestException("Choisissez une image PNG, JPEG ou WebP valide.");
    }

    public Resource read(String name) {
        if (!FILE.matcher(name).matches() || !Files.isRegularFile(directory.resolve(name), LinkOption.NOFOLLOW_LINKS)) {
            throw new NotFoundException("Image introuvable.");
        }
        return new FileSystemResource(directory.resolve(name));
    }

    public void deleteImage(String url) {
        if (url == null || !url.startsWith(PREFIX)) return;
        String name = url.substring(PREFIX.length());
        if (!FILE.matcher(name).matches()) return;
        try {
            Files.deleteIfExists(directory.resolve(name));
        } catch (IOException ex) {
            log.warn("Impossible de supprimer la photo {}", name, ex);
        }
    }
}
