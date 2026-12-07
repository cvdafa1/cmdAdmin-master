package com.cmdadmin.common.utils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * 验证码工具类
 * 生成简单的算术验证码（如：3 + 5 = ?）
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public class CaptchaUtils {

    private static final Random random = new Random();

    /**
     * 验证码字符集（用于混淆）
     */
    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    /**
     * 验证码结果类
     */
    public static class CaptchaResult {
        private final String code;      // 验证码图片Base64
        private final String result;    // 正确答案
        private final String uuid;      // 唯一标识

        public CaptchaResult(String code, String result, String uuid) {
            this.code = code;
            this.result = result;
            this.uuid = uuid;
        }

        public String getCode() {
            return code;
        }

        public String getResult() {
            return result;
        }

        public String getUuid() {
            return uuid;
        }
    }

    /**
     * 生成算术验证码
     *
     * @param uuid 唯一标识
     * @return 验证码结果
     */
    public static CaptchaResult generateMathCaptcha(String uuid) {
        // 生成两个随机数（1-20）
        int num1 = random.nextInt(20) + 1;
        int num2 = random.nextInt(20) + 1;

        // 随机选择运算符（+、-、*）
        String[] operators = {"+", "-", "*"};
        String operator = operators[random.nextInt(operators.length)];

        // 计算结果
        int result;
        String expression;
        switch (operator) {
            case "+":
                result = num1 + num2;
                expression = num1 + " + " + num2 + " = ?";
                break;
            case "-":
                // 确保结果为正数
                if (num1 < num2) {
                    int temp = num1;
                    num1 = num2;
                    num2 = temp;
                }
                result = num1 - num2;
                expression = num1 + " - " + num2 + " = ?";
                break;
            case "*":
                // 乘法使用较小的数字
                num1 = random.nextInt(9) + 1;
                num2 = random.nextInt(9) + 1;
                result = num1 * num2;
                expression = num1 + " × " + num2 + " = ?";
                break;
            default:
                result = num1 + num2;
                expression = num1 + " + " + num2 + " = ?";
        }

        // 生成验证码图片
        String base64Image = generateCaptchaImage(expression);

        return new CaptchaResult(base64Image, String.valueOf(result), uuid);
    }

    /**
     * 生成验证码图片（Base64格式）
     *
     * @param text 验证码文本
     * @return Base64编码的图片
     */
    private static String generateCaptchaImage(String text) {
        // 根据文本长度动态计算图片宽度，确保显示完整
        // 每个字符约18px + 左右边距40px
        int baseWidth = Math.max(180, text.length() * 18 + 40);
        int height = 40;

        // 创建图片
        BufferedImage image = new BufferedImage(baseWidth, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 设置背景色
        g.setColor(new Color(240, 240, 240));
        g.fillRect(0, 0, baseWidth, height);

        // 添加干扰线
        g.setColor(new Color(200, 200, 200));
        for (int i = 0; i < 5; i++) {
            int x1 = random.nextInt(baseWidth);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(baseWidth);
            int y2 = random.nextInt(height);
            g.drawLine(x1, y1, x2, y2);
        }

        // 添加干扰点
        for (int i = 0; i < 30; i++) {
            int x = random.nextInt(baseWidth);
            int y = random.nextInt(height);
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            g.fillRect(x, y, 1, 1);
        }

        // 绘制文字 - 使用合适的字体大小
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.setColor(new Color(50, 50, 50));

        // 计算文字位置使其居中
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        // 确保文字不会超出边界，强制增加左右边距
        int x = Math.max(20, (baseWidth - textWidth) / 2);
        // 如果计算的位置导致右边超出，调整左边距
        if (x + textWidth > baseWidth - 20) {
            x = baseWidth - textWidth - 20;
        }
        int y = ((height - fm.getHeight()) / 2) + fm.getAscent();

        // 绘制文字（带轻微扭曲效果）
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int charX = x + fm.stringWidth(text.substring(0, i));
            int charY = y + random.nextInt(4) - 2; // 上下随机偏移（减小偏移幅度）
            g.drawString(String.valueOf(c), charX, charY);
        }

        g.dispose();

        // 转换为Base64
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(image, "png", baos);
            byte[] imageBytes = baos.toByteArray();
            return "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 生成随机字符串验证码（备选方案）
     *
     * @param uuid 唯一标识
     * @param length 验证码长度
     * @return 验证码结果
     */
    public static CaptchaResult generateStringCaptcha(String uuid, int length) {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }

        String base64Image = generateCaptchaImage(code.toString());
        return new CaptchaResult(base64Image, code.toString(), uuid);
    }
}
