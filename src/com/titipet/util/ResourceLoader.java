package com.titipet.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Nạp tài nguyên (ảnh, HTML) qua classpath để chạy giống nhau trong IDE và trong JAR.
 * Đường dẫn tính từ gốc classpath, ví dụ "resources/icons/kho/search.png" hoặc "assets/pos/logo.png".
 * Cấu hình có bí mật (config/db.properties, config/invoice.key) KHÔNG nạp qua đây.
 */
public final class ResourceLoader {
    private ResourceLoader() { }

    /** URL của tài nguyên trên classpath, hoặc null nếu không có. */
    public static URL url(String path) {
        String p = path.replace('\\', '/');
        while (p.startsWith("/")) p = p.substring(1);
        ClassLoader loader = ResourceLoader.class.getClassLoader();
        return loader.getResource(p);
    }

    /** Đọc ảnh từ classpath; null nếu thiếu hoặc không đọc được (có ghi log lỗi). */
    public static BufferedImage image(String path) {
        URL url = url(path);
        if (url == null) {
            System.err.println("Không tìm thấy ảnh trong classpath: " + path);
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException ex) {
            System.err.println("Không đọc được ảnh: " + path + " (" + ex.getMessage() + ")");
            return null;
        }
    }

    /**
     * Chép tài nguyên ra thư mục tạm để trình duyệt/hệ điều hành mở được (URL jar: không mở được).
     * @return đường dẫn file tạm, hoặc null nếu tài nguyên không tồn tại
     */
    public static Path extractToTemp(String path, Path dir) throws IOException {
        URL url = url(path);
        if (url == null) return null;
        Path target = dir.resolve(path.substring(path.lastIndexOf('/') + 1));
        try (InputStream in = url.openStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return target;
    }
}
