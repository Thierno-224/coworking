package com.tmb.coworking.room;

import com.tmb.coworking.exceptions.BadRequestException;
import com.tmb.coworking.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.*;

class ImageStorageServiceTest {
    @TempDir Path directory;

    @Test
    void storesTheDecodedImageAndRemovesIt() throws Exception {
        ImageStorageService images = new ImageStorageService(directory);
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 3, BufferedImage.TYPE_INT_ARGB), "png", bytes);
        String url = images.saveImage(new MockMultipartFile("image", "portrait.png", "image/png", bytes.toByteArray()));
        String file = Path.of(url).getFileName().toString();
        assertThat(url).startsWith("/uploads/rooms/").endsWith(".png");
        assertThat(ImageIO.read(images.read(file).getFile()).getWidth()).isEqualTo(4);
        images.deleteImage(url);
        assertThatThrownBy(() -> images.read(file)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void rejectsUnreadablePhoto() {
        var images = new ImageStorageService(directory);
        var photo = new MockMultipartFile("image", "room.png", "image/png", new byte[]{1, 2, 3});
        assertThatThrownBy(() -> images.saveImage(photo)).isInstanceOf(BadRequestException.class);
    }
}
