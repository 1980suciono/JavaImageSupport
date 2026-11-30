package com.indolibs.libs;

import com.indolibs.libs.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;

public class JavaImageSupport extends CacheManager2{
   
    public JavaImageSupport(File cacheDir) {
        super(cacheDir);
    }
	
    public BufferedImage retrieveImage(String str, int downScale)throws Exception{
		byte[] imageBytes = retrieveData(str);
        return bytesToImage(imageBytes,downScale);
    }
	
	public BufferedImage retrieveImage(String str)throws Exception{
        return retrieveImage(str, 1);
    }
	
	public BufferedImage bytesToImage(byte[] imageBytes, int downScale)throws Exception{
		if (imageBytes == null || imageBytes.length == 0) {
            return null;
        }
       
		try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageBytes)) {
			BufferedImage bufferedImage = ImageIO.read(byteArrayInputStream);
			if (bufferedImage == null&& downScale < 1) {
				return null;
			}		
			return bufferedImage = resizeImage(bufferedImage, downScale);
		}
        
    }

    public byte[] imageToBytes(BufferedImage bufferedImage)throws Exception {
		if (bufferedImage == null) return null;
        try(ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            ImageIO.write(bufferedImage, "png", byteArrayOutputStream);
			return byteArrayOutputStream.toByteArray();
        }
    }
	
	public BufferedImage resizeImage(byte[] imageBytes, int reqWidth, int reqHeight) throws Exception {
		if (imageBytes == null || imageBytes.length == 0) {
            return null;
        }
		try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageBytes)) {
            BufferedImage originalImage = ImageIO.read(byteArrayInputStream);
            if (originalImage == null) {
                return null;
            }
			
            return resizeImage(originalImage,reqWidth,reqHeight);
        }
    }
	
	public BufferedImage resizeImage(BufferedImage originalImage, int reqWidth, int reqHeight){
		if (originalImage == null) {
            return null;
        }
		
		if (reqWidth < 1) reqWidth = 1;
        if (reqHeight < 1) reqHeight = 1;

		int imageType = (originalImage.getType() == 0) ? BufferedImage.TYPE_INT_ARGB : originalImage.getType();
		BufferedImage resizedImage = new BufferedImage(reqWidth, reqHeight, imageType);
		
        Graphics2D g2d = resizedImage.createGraphics();
 
		try {
			//g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); //Cukup halus dan cepat
			g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC); // Halus & detail terjaga tapi lambat
			g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			g2d.drawImage(originalImage, 0, 0, reqWidth, reqHeight, null);
			
		} finally {
			g2d.dispose();
		}
		return resizedImage;
	}
	
    private BufferedImage resizeImage(BufferedImage originalImage, int downScale){
        if (downScale <= 1) {
            return originalImage;
        }
        
        int newWidth = originalImage.getWidth() / downScale;
        int newHeight = originalImage.getHeight() / downScale;

        if (newWidth < 1) newWidth = 1;
        if (newHeight < 1) newHeight = 1;

        return resizeImage(originalImage,newWidth,newHeight);
    }
	
}