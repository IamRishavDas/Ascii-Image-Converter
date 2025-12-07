import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import javax.imageio.ImageIO;


enum ImageFormat{
    
    JPG("jpg"),
    JPEG("jpeg"),
    PNG("png"),
    GIF("gif");

    public String string;
    ImageFormat(String imageFormat) {
        this.string = imageFormat;
    }
}

public class Main{

    private static final int SCALING_FACTOR = 8;

    private BufferedImage downscaleImage(BufferedImage originalImage, int targetWidth, int targetHeight) throws IOException {
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics2D = resizedImage.createGraphics();
        graphics2D.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        graphics2D.dispose();
        return resizedImage;
    }

    private void saveImage(BufferedImage image, String imageName, ImageFormat imageFormat) throws IOException{
        File outputfile = new File(imageName); 
        ImageIO.write(image, imageFormat.string, outputfile);
    }

    private BufferedImage grayscaleImage(BufferedImage originalImage){
        BufferedImage image = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(), BufferedImage.TYPE_INT_RGB);

        for(int y=0; y<originalImage.getHeight(); y++){
            for(int x=0; x<originalImage.getWidth(); x++){
                var color = new Color(originalImage.getRGB(x, y));

                var rgb = color.getRGB();
                int red   = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue  = rgb & 0xFF;

                int avg = (red + green + blue) / 3;
                int newRGB = (avg << 16) | (avg << 8) | avg;

                var newColor = new Color(newRGB);
                image.setRGB(x, y, newColor.getRGB());
            }
        }

        return image;
    }

    @SuppressWarnings("unused")
    private void getImageStrip(BufferedImage image) throws IOException{
        saveImage(image.getSubimage(8 , 0, SCALING_FACTOR, SCALING_FACTOR), "strip_iamge.png", ImageFormat.PNG);
    }

    private void replaceImageWithAscii(BufferedImage image, BufferedImage asciiImage) throws IOException{
        var map = new HashMap<Integer, Integer>();
        for(int y = 0; y<image.getHeight(); y++){
            for(int x = 0; x<image.getWidth(); x++){
                int grayValue = (image.getRGB(x, y) >> 16) & 0xFF;
                grayValue %= 10;
                map.put(grayValue, map.getOrDefault(grayValue, 0) + 1);
            }
        }
        System.out.println(map);

        BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics2d = newImage.createGraphics();
        graphics2d.setBackground(Color.WHITE);

        for(int y = 0; y<image.getHeight(); y++){
            for(int x = 0; x<image.getWidth(); x++){
                int grayValue = (image.getRGB(x, y) >> 16) & 0xFF;
                grayValue %= 10;
                if(grayValue == 0) continue;
                map.put(grayValue, map.getOrDefault(grayValue, 0) + 1);
                graphics2d.drawImage(asciiImage.getSubimage(grayValue * 8, 0, SCALING_FACTOR, SCALING_FACTOR), x * SCALING_FACTOR, y * SCALING_FACTOR, null);
            }
        }
        graphics2d.dispose();
        saveImage(newImage, "ascii_image.png", ImageFormat.PNG);
    }

    public static void main(String[] args){
        try {
            BufferedImage image = ImageIO.read(new File("apple.jpg"));
            var newImage = new Main().downscaleImage(image, image.getWidth() / SCALING_FACTOR, image.getHeight() / SCALING_FACTOR);
            // new Main().saveImage(new Main().grayscaleImage(newImage), "gray_image.jpg", ImageFormat.JPG);
            // new Main().getImageStrip(ImageIO.read(new File("ascii.png")));
            new Main().replaceImageWithAscii(new Main().grayscaleImage(newImage), ImageIO.read(new File("ascii.png")));
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println(e);
        }
    }
}