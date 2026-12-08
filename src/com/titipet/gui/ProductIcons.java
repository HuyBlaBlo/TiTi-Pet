package com.titipet.gui;

import javax.swing.ImageIcon;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

/** Ảnh PNG minh họa sản phẩm theo tên (thay emoji, không phụ thuộc font hệ thống). */
public final class ProductIcons {
    private static final String ROOT = "resources/icons/";
    private static final String DEFAULT_FILE = "product.png";
    private static final String DEFAULT_FOLDER = "kho";
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    /** Thứ tự quan trọng: từ khóa đứng trước được ưu tiên. Từ khóa đã bỏ dấu, lowercase. */
    private static final String[][] RULES = {
        {"pate", "pate.png"}, {"thuc an uot", "pate.png"},
        {"hat", "miuna.png"}, {"thuc an kho", "miuna.png"},
        {"snack", "fish.png"}, {"ca hoi", "fish.png"}, {"ca ngu", "fish.png"}, {"ca bien", "fish.png"},
        {"do choi", "dog-toy.png"}, {"cay cao", "dog-toy.png"}, {"bong", "dog-toy.png"},
        {"day dat", "leash.png"}, {"vong co", "leash.png"},
        {"quan ao", "clothes.png"}, {"ao ", "clothes.png"}, {"quan", "clothes.png"}, {"giay", "clothes.png"},
        {"ta ", "diaper.png"}, {"bim", "diaper.png"}, {"tham ve sinh", "diaper.png"},
        {"no ", "bow-tie.png"}, {"phu kien", "bow-tie.png"}, {"topping", "bow-tie.png"}, {"banh", "bow-tie.png"},
    };

    private ProductIcons() { }

    /** Tên file ảnh theo tên sản phẩm, hoặc defaultFile nếu không khớp từ khóa nào. */
    public static String fileTheoTen(String tenSanPham, String defaultFile) {
        String s = Normalizer.normalize(tenSanPham == null ? "" : tenSanPham, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd').replace('Đ', 'D').toLowerCase();
        s = " " + s + " ";
        for (String[] r : RULES) {
            String k = r[0];
            boolean wordKey = k.length() <= 3; // từ ngắn phải khớp nguyên từ để tránh "ao" trong "bao"
            if (wordKey ? s.contains(" " + k.trim() + " ") : s.contains(k)) return r[1];
        }
        return defaultFile;
    }

    /** Icon sản phẩm trong thư mục, có cache; null nếu không tìm thấy ảnh. */
    public static ImageIcon icon(String folder, String tenSanPham, String defaultFile, int size) {
        String file = fileTheoTen(tenSanPham, defaultFile == null ? DEFAULT_FILE : defaultFile);
        ImageIcon icon = load(folder, file, size);
        return icon != null ? icon : load(DEFAULT_FOLDER, DEFAULT_FILE, size);
    }

    /** Icon đơn lẻ theo thư mục/tên file, có cache; null nếu thiếu ảnh. */
    public static synchronized ImageIcon load(String folder, String file, int size) {
        String key = folder + "/" + file + "@" + size;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        ImageIcon icon = PosUI.assetIcon(ROOT + folder + "/" + file, size, size);
        CACHE.put(key, icon);
        return icon;
    }
}
