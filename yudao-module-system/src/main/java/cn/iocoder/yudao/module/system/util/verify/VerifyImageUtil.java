package cn.iocoder.yudao.module.system.util.verify;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class VerifyImageUtil {

    public static final List<Image> VERIFY_IMG = new ArrayList<>();

    static {
        for (int i = 1; i < 24; ++i) {
            VERIFY_IMG.add(readImage("verifyImg/" + i + ".jpg"));
        }
    }

    private VerifyImageUtil() {
    }

    private static Image readImage(String path) {
        try {
            return ImageIO.read(Objects.requireNonNull(VerifyImageUtil.class.getClassLoader().getResource(path)));
        } catch (Exception e) {
            throw new IllegalStateException("读取验证码背景失败: " + path, e);
        }
    }

    public static Image getRandomImage() {
        return VERIFY_IMG.get((int) (Math.random() * VERIFY_IMG.size()));
    }

    public static void addNoise(BufferedImage image, int numPixels, int noiseIntensity) {
        Random random = new Random();
        for (int i = 0; i < numPixels; ++i) {
            int x = random.nextInt(image.getWidth());
            int y = random.nextInt(image.getHeight());
            Color color = new Color(image.getRGB(x, y), true);
            int red = clamp(color.getRed() + random.nextInt(noiseIntensity) - noiseIntensity / 2);
            int green = clamp(color.getGreen() + random.nextInt(noiseIntensity) - noiseIntensity / 2);
            int blue = clamp(color.getBlue() + random.nextInt(noiseIntensity) - noiseIntensity / 2);
            image.setRGB(x, y, new Color(red, green, blue, color.getAlpha()).getRGB());
        }
    }

    private static int clamp(int value) {
        return Math.min(Math.max(value, 0), 255);
    }

}
