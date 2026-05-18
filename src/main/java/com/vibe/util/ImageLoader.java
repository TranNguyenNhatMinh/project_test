package com.vibe.util;

import javafx.scene.image.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;

public class ImageLoader {

    private static final Logger log = LoggerFactory.getLogger(ImageLoader.class);
    private static final String DEFAULT_COVER   = "/images/default_cover.png";
    private static final String DEFAULT_AVATAR  = "/images/default_avatar.png";

    private ImageLoader() {}

    /** Load ảnh từ classpath; trả về ảnh mặc định nếu không tìm thấy */
    public static Image loadCover(String resourcePath) {
        return load(resourcePath, DEFAULT_COVER);
    }

    public static Image loadAvatar(String resourcePath) {
        return load(resourcePath, DEFAULT_AVATAR);
    }

    private static Image load(String path, String fallback) {
        if (path != null && !path.isBlank()) {
            try (InputStream in = ImageLoader.class.getResourceAsStream(path)) {
                if (in != null) {
                    return new Image(in);
                }
            } catch (Exception e) {
                log.debug("Cannot load image '{}': {}", path, e.getMessage());
            }
        }
        // Fallback về ảnh placeholder trong resources
        try (InputStream in = ImageLoader.class.getResourceAsStream(fallback)) {
            if (in != null) return new Image(in);
        } catch (Exception e) {
            log.warn("Fallback image '{}' not found", fallback);
        }
        // Trả về ảnh trắng 1x1 nếu mọi fallback đều thất bại
        return new Image("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==");
    }
}
