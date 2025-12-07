import java.awt.Graphics2D;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

class InvalidHashLengthException extends Exception{
    public InvalidHashLengthException(String msg) {
        super(msg);
    }
}

public class ImagePHash{
    
    private int size = 32;
    private int smallerSize = 8;

    private double[] c;

    public ImagePHash(){
        initCoefficients();
    }

    public ImagePHash(int size, int smallersize) {
        this.size = size;
        this.smallerSize = smallersize;
        initCoefficients();
    }

    private void initCoefficients(){
        c = new double[size];
        for(int i=0; i<size; i++){
            c[i] = 1;
        }
        c[0] = 1/Math.sqrt(2);
    }

    private BufferedImage resize(BufferedImage image, int width, int height){
        BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics2D = resizedImage.createGraphics();
        graphics2D.drawImage(image, 0 , 0, width, height, null);
        graphics2D.dispose();
        return resizedImage;
    }

    private BufferedImage grayScale(BufferedImage image){
        ColorConvertOp colorConvertOp = new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null);
        colorConvertOp.filter(image, image);
        return image;
    }

    private double getBlue(BufferedImage image, int x, int y){
        return (image.getRGB(x, y)) & 0xff;
    }

    private double[][] applyDCT(double[][] f) {
		int N = size;

		double[][] F = new double[N][N];
		for (int u = 0; u < N; u++) {
			for (int v = 0; v < N; v++) {
				double sum = 0.0;
				for (int i = 0; i < N; i++) {
					for (int j = 0; j < N; j++) {
						sum += Math.cos(((2 * i + 1) / (2.0 * N)) * u * Math.PI)
								* Math.cos(((2 * j + 1) / (2.0 * N)) * v * Math.PI) * (f[i][j]);
					}
				}
				sum *= ((c[u] * c[v]) / 4.0);
				F[u][v] = sum;
			}
		}
		return F;
	}

    private int distance(String s1, String s2) throws InvalidHashLengthException{
        if(s1.length() != s2.length()) throw new InvalidHashLengthException("Both hash lengths has to be same");
        int counter = 0;
        for(int k = 0; k < s1.length(); k++){
            if(s1.charAt(k) != s2.charAt(k)) counter++;
        }
        return counter;
    }

    private String getHash(InputStream is) throws IOException{
        BufferedImage image = ImageIO.read(is);
        image = resize(image, size, size);
        image = grayScale(image);

        double[][] vals = new double[size][size];
        for(int x = 0; x < image.getWidth(); x++){
            for(int y = 0; y < image.getHeight(); y++){
                vals[x][y] = getBlue(image, x, y);
            }
        }

        double[][] dctVals = applyDCT(vals);

        double total = 0;

		for (int x = 0; x < smallerSize; x++) {
			for (int y = 0; y < smallerSize; y++) {
				total += dctVals[x][y];
			}
		}
		total -= dctVals[0][0];

		double avg = total / (double) ((smallerSize * smallerSize) - 1);

        String hash = "";

		for (int x = 0; x < smallerSize; x++) {
			for (int y = 0; y < smallerSize; y++) {
				if (x != 0 && y != 0) {
					hash += (dctVals[x][y] > avg ? "1" : "0");
				}
			}
		}

		return hash;
    }

}