package cn.iocoder.yudao.module.system.util.verify;

import cn.iocoder.yudao.module.system.controller.admin.account.vo.VerifyPointVO;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VerifyImageRender {

    private static final boolean DEBUG_ENABLE = false;
    private static final List<String> FONTS = List.of("QIJIC", "Microsoft YaHei", "SimHei", "SansSerif");
    private static final String[] TEXT_ARRAY = "炸鸡排,炸鸡块,炸鸡腿,南煎丸子,文思豆腐,红烧肉,葱烧海参,糖醋排骨,糖醋里脊,扬州炒饭,麻婆豆腐,大煮干丝,皮蛋豆腐,涮羊肉,芫爆散丹,锅包肉,回锅肉,叉烧肉,生鱼片,鲔鱼片,鲷鱼片,象拔蚌,三文鱼,炸薯条,白切鸡,白切鸭,黄焖鸡,盐焗鸡,海蜇头,比目鱼,东星斑,面包蟹,帝王蟹,大麦茶,乌冬面,石锅拌饭,铁观音,大红袍,金骏眉,龙井茶,炸酱面,烤红薯,巧克力,口香糖,芒果汁,苹果汁,土豆泥,刀削面,车仔面,羊杂汤,羊杂面,小馄饨,大馄饨,提拉米苏,卡布奇诺,戚风蛋糕,焦糖布丁,抹茶蛋糕,红烧排骨,响油鳝糊,葱油面,梅菜扣肉,珍珠奶茶,摩卡咖啡,冰淇淋,辣椒炒肉,酸菜鱼,瘦肉丸,卤肉饭,小笼包,灌汤包,螺蛳粉,驴肉火烧,毛血旺,辣子鸡,麻辣香锅,爆炒牛蛙,剁椒鱼头,蛋炒饭,酱香饼".split(",");

    public static final int VERIFY_IMG_WIDTH = 240;
    public static final int VERIFY_IMG_HEIGHT = 240;
    public static final int VERIFY_IMG_NOISE_NUMBER = 32767;
    public static final int VERIFY_IMG_STRENGTH = 64;
    public static final int BASE_IMG_SIZE = 74;
    public static final int BASE_FONT_SIZE = 50;
    public static final int BASE_IMG_FONT_MAX_DIFF = 80 * 80;
    public static final int TEXT_FONT_NOISE_NUMBER = 700;
    public static final int TEXT_FONT_NOISE_STRENGTH = 1;
    public static final int TEXT_IMG_SIZE = 50;
    public static final int TEXT_FONT_SIZE = 30;
    public static final int TEXT_FONT_WEIGHT = 8;
    public static final int TEXT_IMG_NOISE_NUMBER = 255;
    public static final int TEXT_IMG_NOISE_STRENGTH = 1;

    private VerifyImageRender() {
    }

    public static VerifyImageData renderImage() {
        List<BufferedImage> strImgList = new ArrayList<>();
        BufferedImage image = new BufferedImage(VERIFY_IMG_WIDTH, VERIFY_IMG_HEIGHT, BufferedImage.TYPE_INT_RGB);
        BufferedImage background = new BufferedImage(VERIFY_IMG_WIDTH, VERIFY_IMG_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics bgGraphics = background.getGraphics();
        bgGraphics.drawImage(VerifyImageUtil.getRandomImage(), 0, 0, VERIFY_IMG_WIDTH, VERIFY_IMG_HEIGHT, null);
        bgGraphics.dispose();
        VerifyImageUtil.addNoise(background, VERIFY_IMG_NOISE_NUMBER, VERIFY_IMG_STRENGTH);

        Graphics g = image.getGraphics();
        g.fillRect(0, 0, VERIFY_IMG_WIDTH, VERIFY_IMG_HEIGHT);
        g.setColor(Color.BLACK);
        g.drawImage(background, 0, 0, null);

        String chooseStr = TEXT_ARRAY[(int) (Math.random() * TEXT_ARRAY.length)];
        List<Point> pointList = new ArrayList<>();
        for (int strId = 0; pointList.size() < chooseStr.length(); ) {
            boolean isOk = true;
            char ch = chooseStr.charAt(strId);
            Point point = new Point((int) (Math.random() * (VERIFY_IMG_WIDTH - BASE_IMG_SIZE)),
                    (int) (Math.random() * (VERIFY_IMG_HEIGHT - BASE_IMG_SIZE)));

            for (Point p : pointList) {
                if (BASE_IMG_FONT_MAX_DIFF > distanceSquare(point, p)) {
                    isOk = false;
                    break;
                }
            }
            if (!isOk) {
                continue;
            }
            strId++;

            double rotationAngle = Math.toRadians(Math.random() * 180 - 90);
            double scaleX = Math.random() * 0.8 + 0.6;
            double scaleY = Math.random() * 0.8 + 0.6;
            String font = FONTS.get((int) (Math.random() * FONTS.size()));

            BufferedImage strImg = new BufferedImage(BASE_IMG_SIZE, BASE_IMG_SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = strImg.createGraphics();
            if (DEBUG_ENABLE) {
                g2d.setColor(Color.RED);
                g2d.fillRect(0, 0, BASE_IMG_SIZE, BASE_IMG_SIZE);
                g2d.setComposite(AlphaComposite.Clear);
                g2d.fillRect(1, 1, BASE_IMG_SIZE - 2, BASE_IMG_SIZE - 2);
            }
            g2d.setComposite(AlphaComposite.SrcOver);
            AffineTransform transform = new AffineTransform();
            transform.rotate(rotationAngle, BASE_IMG_SIZE * scaleX / 2.0, BASE_IMG_SIZE * scaleY / 2.0);
            transform.scale(scaleX, scaleY);
            g2d.setTransform(transform);
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font(font, Font.BOLD, BASE_FONT_SIZE + 1));
            g2d.drawString(String.valueOf(ch), (BASE_IMG_SIZE - BASE_FONT_SIZE) / 2f, (BASE_IMG_SIZE + BASE_FONT_SIZE) / 2.2f);
            g2d.setColor(getRelativelyColor(new Color(image.getRGB(point.x, point.y))));
            g2d.setFont(new Font(font, Font.BOLD, BASE_FONT_SIZE));
            g2d.drawString(String.valueOf(ch), (BASE_IMG_SIZE - BASE_FONT_SIZE) / 2f, (BASE_IMG_SIZE + BASE_FONT_SIZE) / 2.2f);
            g2d.dispose();
            g.drawImage(strImg, point.x, point.y, null);

            BufferedImage fullImg = new BufferedImage(VERIFY_IMG_WIDTH, VERIFY_IMG_HEIGHT, BufferedImage.TYPE_INT_ARGB);
            VerifyImageUtil.addNoise(fullImg, TEXT_FONT_NOISE_NUMBER, TEXT_FONT_NOISE_STRENGTH);
            g.drawImage(fullImg, 0, 0, null);

            point.x = (int) (point.x + 0.4 * scaleX * BASE_IMG_SIZE);
            point.y = (int) (point.y + 0.4 * scaleY * BASE_IMG_SIZE);
            strImgList.add(renderTextImage(ch, font));
            pointList.add(point);
        }
        g.dispose();

        BufferedImage textImg = new BufferedImage(chooseStr.length() * TEXT_IMG_SIZE, TEXT_IMG_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = textImg.createGraphics();
        g2d.fillRect(0, 0, chooseStr.length() * TEXT_IMG_SIZE, TEXT_IMG_SIZE);
        List<VerifyPointVO> outPoints = new ArrayList<>();
        for (int i = 0; i < pointList.size(); i++) {
            g2d.drawImage(strImgList.get(i), i * TEXT_IMG_SIZE, 0, null);
            outPoints.add(new VerifyPointVO(pointList.get(i).x, pointList.get(i).y));
        }
        g2d.dispose();

        String verifyImgFile = UUID.randomUUID().toString();
        String textImgFile = UUID.randomUUID().toString();
        writeTempImage(image, verifyImgFile);
        writeTempImage(textImg, textImgFile);
        return new VerifyImageData(UUID.randomUUID().toString(), verifyImgFile, textImgFile, outPoints);
    }

    private static BufferedImage renderTextImage(char ch, String font) {
        double radians = Math.toRadians(Math.random() * 60.0 - 30.0);
        double scaleX = Math.random() * 0.4 + 0.8;
        double scaleY = Math.random() * 0.4 + 0.8;
        BufferedImage textImg = new BufferedImage(TEXT_IMG_SIZE, TEXT_IMG_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D textImgG2d = textImg.createGraphics();
        if (DEBUG_ENABLE) {
            textImgG2d.setColor(Color.BLUE);
            textImgG2d.fillRect(0, 0, TEXT_IMG_SIZE, TEXT_IMG_SIZE);
            textImgG2d.setComposite(AlphaComposite.Clear);
            textImgG2d.fillRect(1, 1, TEXT_IMG_SIZE - 2, TEXT_IMG_SIZE - 2);
        }
        textImgG2d.setComposite(AlphaComposite.SrcOver);
        AffineTransform transform = new AffineTransform();
        transform.rotate(radians, TEXT_FONT_SIZE * scaleX / 1.5, TEXT_FONT_SIZE * scaleY / 1.5);
        textImgG2d.setTransform(transform);
        textImgG2d.setColor(Color.BLACK);
        textImgG2d.setFont(new Font(font, Font.BOLD, TEXT_FONT_SIZE + TEXT_FONT_WEIGHT));
        textImgG2d.drawString(String.valueOf(ch), (TEXT_IMG_SIZE - TEXT_FONT_SIZE - TEXT_FONT_WEIGHT) / 2f,
                (TEXT_IMG_SIZE + TEXT_FONT_SIZE + TEXT_FONT_WEIGHT) / 2.2f);
        textImgG2d.setFont(new Font(font, Font.PLAIN, TEXT_FONT_SIZE));
        textImgG2d.setColor(Color.WHITE);
        textImgG2d.drawString(String.valueOf(ch), (TEXT_IMG_SIZE - TEXT_FONT_SIZE) / 2f,
                (TEXT_IMG_SIZE + TEXT_FONT_SIZE) / 2.2f);
        textImgG2d.dispose();
        VerifyImageUtil.addNoise(textImg, TEXT_IMG_NOISE_NUMBER, TEXT_IMG_NOISE_STRENGTH);
        return textImg;
    }

    private static void writeTempImage(BufferedImage image, String uid) {
        File file = new File("temp/" + uid + ".webp");
        try {
            Files.createDirectories(file.toPath().getParent());
            ImageIO.write(image, "png", file);
        } catch (IOException e) {
            throw new IllegalStateException("写入验证码临时图片失败", e);
        }
    }

    private static int distanceSquare(Point point, Point other) {
        return Math.abs(point.x - other.x) * Math.abs(point.x - other.x)
                + Math.abs(point.y - other.y) * Math.abs(point.y - other.y);
    }

    private static Color getRelativelyColor(Color color) {
        float[] hsbValues = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsbValues);
        float adjustedValue = hsbValues[2] < 0.5F ? 0.8F : 0.2F;
        return Color.getHSBColor(hsbValues[0], hsbValues[1], adjustedValue);
    }

}
