package com.captionstudio.backend.service;

import com.captionstudio.backend.config.UploadProperties;
import com.captionstudio.backend.exception.ImageTooLargeException;
import com.captionstudio.backend.exception.InvalidImageException;
import com.captionstudio.backend.exception.UnsupportedImageTypeException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Validates uploaded multipart image files (JPG, PNG, WEBP) by size, declared content type, and magic-byte signature.
 */
@Service
public class ImageValidationService {

    private static final Set<String> ALLOWED_DECLARED_MIME_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp",
            "application/octet-stream"
    );

    private final UploadProperties uploadProperties;

    public ImageValidationService(UploadProperties uploadProperties) {
        this.uploadProperties = uploadProperties;
    }

    public ValidatedImage validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("Uploaded image file is empty. Please select a valid image.");
        }

        long maxSizeBytes = uploadProperties.maxSizeBytes();
        if (file.getSize() > maxSizeBytes) {
            throw new ImageTooLargeException(
                    "Uploaded image exceeds the maximum allowed size of " + (maxSizeBytes / (1024 * 1024)) + " MB."
            );
        }

        String declaredMimeType = normalizeMimeType(file.getContentType());
        if (declaredMimeType != null && !ALLOWED_DECLARED_MIME_TYPES.contains(declaredMimeType)) {
            throw new UnsupportedImageTypeException(
                    "Unsupported image media type '" + declaredMimeType + "'. Please upload a JPG, PNG, or WEBP image."
            );
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new InvalidImageException("Unable to read uploaded image bytes.", ex);
        }

        if (bytes.length == 0) {
            throw new InvalidImageException("Uploaded image file is empty. Please select a valid image.");
        }

        if (bytes.length > maxSizeBytes) {
            throw new ImageTooLargeException(
                    "Uploaded image exceeds the maximum allowed size of " + (maxSizeBytes / (1024 * 1024)) + " MB."
            );
        }

        String detectedMimeType = detectImageMimeType(bytes);
        if (detectedMimeType == null) {
            throw new UnsupportedImageTypeException(
                    "Unsupported or unrecognized image file content. Please upload a valid JPG, PNG, or WEBP image."
            );
        }

        String filename = file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename();
        return new ValidatedImage(bytes, detectedMimeType, filename, bytes.length);
    }

    private static String normalizeMimeType(String rawContentType) {
        if (rawContentType == null || rawContentType.isBlank()) {
            return null;
        }
        int semicolonIndex = rawContentType.indexOf(';');
        String base = semicolonIndex >= 0 ? rawContentType.substring(0, semicolonIndex) : rawContentType;
        String trimmed = base.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String detectImageMimeType(byte[] bytes) {
        if (isPng(bytes)) {
            return "image/png";
        }
        if (isJpeg(bytes)) {
            return "image/jpeg";
        }
        if (isWebp(bytes)) {
            return "image/webp";
        }
        return null;
    }

    private static boolean isPng(byte[] bytes) {
        return bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 0x50
                && bytes[2] == 0x4E
                && bytes[3] == 0x47
                && bytes[4] == 0x0D
                && bytes[5] == 0x0A
                && bytes[6] == 0x1A
                && bytes[7] == 0x0A;
    }

    private static boolean isJpeg(byte[] bytes) {
        return bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF;
    }

    private static boolean isWebp(byte[] bytes) {
        if (bytes.length < 12) {
            return false;
        }
        String riff = new String(bytes, 0, 4, StandardCharsets.US_ASCII);
        String webp = new String(bytes, 8, 4, StandardCharsets.US_ASCII);
        return "RIFF".equals(riff) && "WEBP".equals(webp);
    }
}
