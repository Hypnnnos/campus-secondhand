package com.campus.secondhand.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 演示图片初始化器。
 * <p>
 * 为了让提交的源码压缩包不包含任何图片资源，项目首次启动时在 uploads/demo 下
 * 自动生成 SVG 占位图。正式上传的商品图片仍然走文件上传接口。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DemoImageInitializer implements CommandLineRunner {

    @Value("${app.upload-dir}")
    private String uploadDir;

    private static final String[][] COLORS = {
            {"#0f766e", "#14b8a6"}, {"#1d4ed8", "#60a5fa"}, {"#7c3aed", "#c084fc"},
            {"#b45309", "#fbbf24"}, {"#be123c", "#fb7185"}, {"#065f46", "#34d399"},
            {"#9a3412", "#fb923c"}, {"#334155", "#94a3b8"}
    };

    @Override
    public void run(String... args) throws Exception {
        Path demoDir = Path.of(uploadDir, "demo");
        if (Files.exists(demoDir.resolve("p1.svg"))) {
            return;
        }
        Files.createDirectories(demoDir);

        Map<String, String> products = new LinkedHashMap<>();
        products.put("p1", "iPad Air 4");
        products.put("p1b", "iPad Air 4 · 细节");
        products.put("p2", "索尼降噪耳机");
        products.put("p3", "87键机械键盘");
        products.put("p4", "高等数学教材");
        products.put("p5", "考研英语真题");
        products.put("p6", "宜家护眼台灯");
        products.put("p7", "阿迪达斯跑鞋");
        products.put("p8", "小米充电宝");
        products.put("p9", "罗技游戏鼠标");
        products.put("p10", "四级词汇书");

        int i = 0;
        for (Map.Entry<String, String> entry : products.entrySet()) {
            String[] c = COLORS[i++ % COLORS.length];
            write(demoDir.resolve(entry.getKey() + ".svg"),
                    card(600, 400, c[0], c[1], entry.getValue(), "校园二手 · 实拍图"));
        }

        String[][] banners = {
                {"b1", "开学季 · 数码好物专场", "#0f766e", "#0891b2"},
                {"b2", "旧书新知 · 教材五折起", "#7c2d12", "#ea580c"},
                {"b3", "运动装备 · 活力开跑", "#1e3a8a", "#2563eb"}
        };
        for (String[] b : banners) {
            write(demoDir.resolve(b[0] + ".svg"),
                    card(1200, 400, b[2], b[3], b[1], "CAMPUS SECONDHAND MARKET"));
        }

        write(demoDir.resolve("license.svg"),
                card(600, 400, "#334155", "#64748b", "营业执照", "示例资质图片"));
        write(demoDir.resolve("idcard.svg"),
                card(600, 400, "#475569", "#94a3b8", "身份证", "示例资质图片"));
        log.info("演示图片已生成: {}", demoDir.toAbsolutePath());
    }

    private String card(int width, int height, String from, String to, String title, String subtitle) {
        return """
                <svg xmlns="http://www.w3.org/2000/svg" width="%d" height="%d" viewBox="0 0 %d %d">
                  <defs>
                    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
                      <stop offset="0%%" stop-color="%s"/>
                      <stop offset="100%%" stop-color="%s"/>
                    </linearGradient>
                  </defs>
                  <rect width="%d" height="%d" fill="url(#g)"/>
                  <circle cx="%d" cy="%d" r="%d" fill="rgba(255,255,255,0.08)"/>
                  <text x="%d" y="%d" font-size="%d" fill="#ffffff" text-anchor="middle"
                        font-family="Microsoft YaHei, PingFang SC, sans-serif" font-weight="bold">%s</text>
                  <text x="%d" y="%d" font-size="%d" fill="rgba(255,255,255,0.82)" text-anchor="middle"
                        font-family="Microsoft YaHei, PingFang SC, sans-serif">%s</text>
                </svg>
                """.formatted(width, height, width, height, from, to, width, height,
                width * 2 / 3, height / 5, height / 4,
                width / 2, height / 2, height / 11, title,
                width / 2, height / 2 + height / 9, height / 22, subtitle);
    }

    private void write(Path path, String content) throws Exception {
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }
}
