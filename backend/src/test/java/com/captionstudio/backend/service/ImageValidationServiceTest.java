package com.captionstudio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.captionstudio.backend.config.UploadProperties;
import com.captionstudio.backend.exception.ImageTooLargeException;
import com.captionstudio.backend.exception.InvalidImageException;
import com.captionstudio.backend.exception.UnsupportedImageTypeException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class ImageValidationServiceTest {

    private ImageValidationService service;

    @BeforeEach
    void setUp() {
        service = new ImageValidationService(new UploadProperties(1024));
    }

    @Test
    void acceptsValidJpegImage() {
        byte[] jpegBytes = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10};
        MockMultipartFile file = new MockMultipartFile("image", "photo.jpg", "image/jpeg", jpegBytes);

        ValidatedImage result = service.validate(file);

        assertThat(result.mimeType()).isEqualTo("image/jpeg");
        assertThat(result.originalFilename()).isEqualTo("photo.jpg");
        assertThat(result.sizeBytes()).isEqualTo(jpegBytes.length);
    }

    @Test
    void acceptsValidPngAndWebp() {
        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
        byte[] webpBytes = "RIFF1234WEBP".getBytes(StandardCharsets.US_ASCII);

        assertThat(service.validate(new MockMultipartFile("image", "a.png", "image/png", pngBytes)).mimeType())
                .isEqualTo("image/png");
        assertThat(service.validate(new MockMultipartFile("image", "b.webp", "image/webp", webpBytes)).mimeType())
                .isEqualTo("image/webp");
    }

    @Test
    void rejectsGifImage() {
        byte[] gifBytes = "GIF89a123".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile file = new MockMultipartFile("image", "anim.gif", "image/gif", gifBytes);

        assertThatThrownBy(() -> service.validate(file))
                .isInstanceOf(UnsupportedImageTypeException.class)
                .hasMessageContaining("image/gif");
    }

    @Test
    void detectsMimeTypeWhenSentAsOctetStream() {
        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile file = new MockMultipartFile("image", "upload.png", "application/octet-stream", pngBytes);

        ValidatedImage result = service.validate(file);

        assertThat(result.mimeType()).isEqualTo("image/png");
    }

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("image", "empty.jpg", "image/jpeg", new byte[0]);

        assertThatThrownBy(() -> service.validate(file))
                .isInstanceOf(InvalidImageException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void rejectsOversizedFile() {
        byte[] oversized = new byte[2048];
        oversized[0] = (byte) 0xFF;
        oversized[1] = (byte) 0xD8;
        oversized[2] = (byte) 0xFF;
        MockMultipartFile file = new MockMultipartFile("image", "big.jpg", "image/jpeg", oversized);

        assertThatThrownBy(() -> service.validate(file))
                .isInstanceOf(ImageTooLargeException.class);
    }

    @Test
    void rejectsUnsupportedDeclaredMimeType() {
        MockMultipartFile file = new MockMultipartFile(
                "image",
                "vector.svg",
                "image/svg+xml",
                "<svg></svg>".getBytes(StandardCharsets.UTF_8)
        );

        assertThatThrownBy(() -> service.validate(file))
                .isInstanceOf(UnsupportedImageTypeException.class)
                .hasMessageContaining("image/svg+xml");
    }

    @Test
    void rejectsSpoofedImageHeader() {
        MockMultipartFile file = new MockMultipartFile(
                "image",
                "fake.png",
                "image/png",
                "not-really-a-png".getBytes(StandardCharsets.UTF_8)
        );

        assertThatThrownBy(() -> service.validate(file))
                .isInstanceOf(UnsupportedImageTypeException.class);
    }
}
