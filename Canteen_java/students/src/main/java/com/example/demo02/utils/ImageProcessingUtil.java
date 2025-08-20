package com.example.demo02.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 图片处理工具类
 * 提供图片压缩、格式转换、缩略图生成等功能
 * 
 * @author System
 * @since 2025-01-21
 */
@Slf4j
public class ImageProcessingUtil {
    
    // 支持的图片格式
    private static final List<String> SUPPORTED_FORMATS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    
    // 默认压缩质量
    private static final float DEFAULT_QUALITY = 0.8f;
    
    // 默认最大宽度和高度
    private static final int DEFAULT_MAX_WIDTH = 1920;
    private static final int DEFAULT_MAX_HEIGHT = 1080;
    
    // 缩略图尺寸
    private static final int THUMBNAIL_WIDTH = 300;
    private static final int THUMBNAIL_HEIGHT = 300;
    
    /**
     * 压缩图片
     * @param file 原始图片文件
     * @param maxWidth 最大宽度
     * @param maxHeight 最大高度
     * @param quality 压缩质量 (0.0-1.0)
     * @return 压缩后的图片字节数组
     */
    public static byte[] compressImage(MultipartFile file, int maxWidth, int maxHeight, float quality) {
        try {
            BufferedImage originalImage = ImageIO.read(file.getInputStream());
            if (originalImage == null) {
                throw new IllegalArgumentException("无效的图片文件");
            }
            
            // 计算压缩后的尺寸
            Dimension newSize = calculateNewSize(originalImage.getWidth(), originalImage.getHeight(), maxWidth, maxHeight);
            
            // 创建压缩后的图片
            BufferedImage compressedImage = new BufferedImage(
                newSize.width, newSize.height, BufferedImage.TYPE_INT_RGB
            );
            
            Graphics2D g2d = compressedImage.createGraphics();
            
            // 设置高质量渲染参数
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 绘制压缩后的图片
            g2d.drawImage(originalImage, 0, 0, newSize.width, newSize.height, null);
            g2d.dispose();
            
            // 转换为字节数组
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            String formatName = getImageFormat(file.getOriginalFilename());
            
            if ("png".equalsIgnoreCase(formatName)) {
                // PNG格式保持透明度
                ImageIO.write(compressedImage, "png", baos);
            } else {
                // 其他格式转换为JPEG
                ImageIO.write(compressedImage, "jpg", baos);
            }
            
            return baos.toByteArray();
            
        } catch (IOException e) {
            log.error("图片压缩失败", e);
            throw new RuntimeException("图片压缩失败", e);
        }
    }
    
    /**
     * 使用默认参数压缩图片
     * @param file 原始图片文件
     * @return 压缩后的图片字节数组
     */
    public static byte[] compressImage(MultipartFile file) {
        return compressImage(file, DEFAULT_MAX_WIDTH, DEFAULT_MAX_HEIGHT, DEFAULT_QUALITY);
    }
    
    /**
     * 生成缩略图
     * @param file 原始图片文件
     * @param width 缩略图宽度
     * @param height 缩略图高度
     * @return 缩略图字节数组
     */
    public static byte[] generateThumbnail(MultipartFile file, int width, int height) {
        try {
            BufferedImage originalImage = ImageIO.read(file.getInputStream());
            if (originalImage == null) {
                throw new IllegalArgumentException("无效的图片文件");
            }
            
            // 创建缩略图
            BufferedImage thumbnail = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = thumbnail.createGraphics();
            
            // 设置高质量渲染参数
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 计算居中裁剪的位置
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            
            double scaleX = (double) width / originalWidth;
            double scaleY = (double) height / originalHeight;
            double scale = Math.max(scaleX, scaleY);
            
            int scaledWidth = (int) (originalWidth * scale);
            int scaledHeight = (int) (originalHeight * scale);
            
            int x = (width - scaledWidth) / 2;
            int y = (height - scaledHeight) / 2;
            
            // 绘制缩略图
            g2d.drawImage(originalImage, x, y, scaledWidth, scaledHeight, null);
            g2d.dispose();
            
            // 转换为字节数组
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(thumbnail, "jpg", baos);
            
            return baos.toByteArray();
            
        } catch (IOException e) {
            log.error("生成缩略图失败", e);
            throw new RuntimeException("生成缩略图失败", e);
        }
    }
    
    /**
     * 使用默认尺寸生成缩略图
     * @param file 原始图片文件
     * @return 缩略图字节数组
     */
    public static byte[] generateThumbnail(MultipartFile file) {
        return generateThumbnail(file, THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
    }
    
    /**
     * 格式转换
     * @param file 原始图片文件
     * @param targetFormat 目标格式 (jpg, png, webp)
     * @return 转换后的图片字节数组
     */
    public static byte[] convertFormat(MultipartFile file, String targetFormat) {
        try {
            BufferedImage originalImage = ImageIO.read(file.getInputStream());
            if (originalImage == null) {
                throw new IllegalArgumentException("无效的图片文件");
            }
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            
            if ("png".equalsIgnoreCase(targetFormat)) {
                ImageIO.write(originalImage, "png", baos);
            } else if ("webp".equalsIgnoreCase(targetFormat)) {
                // WebP格式需要特殊处理，这里简化为JPEG
                BufferedImage jpgImage = new BufferedImage(
                    originalImage.getWidth(), originalImage.getHeight(), BufferedImage.TYPE_INT_RGB
                );
                Graphics2D g2d = jpgImage.createGraphics();
                g2d.drawImage(originalImage, 0, 0, null);
                g2d.dispose();
                ImageIO.write(jpgImage, "jpg", baos);
            } else {
                // 默认转换为JPEG
                BufferedImage jpgImage = new BufferedImage(
                    originalImage.getWidth(), originalImage.getHeight(), BufferedImage.TYPE_INT_RGB
                );
                Graphics2D g2d = jpgImage.createGraphics();
                g2d.drawImage(originalImage, 0, 0, null);
                g2d.dispose();
                ImageIO.write(jpgImage, "jpg", baos);
            }
            
            return baos.toByteArray();
            
        } catch (IOException e) {
            log.error("图片格式转换失败", e);
            throw new RuntimeException("图片格式转换失败", e);
        }
    }
    
    /**
     * 验证图片文件
     * @param file 图片文件
     * @return 是否为有效图片
     */
    public static boolean isValidImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null) {
            return false;
        }
        
        String format = getImageFormat(filename);
        if (!SUPPORTED_FORMATS.contains(format.toLowerCase())) {
            return false;
        }
        
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            return image != null;
        } catch (IOException e) {
            log.warn("图片文件验证失败: {}", filename, e);
            return false;
        }
    }
    
    /**
     * 获取图片信息
     * @param file 图片文件
     * @return 图片信息对象
     */
    public static ImageInfo getImageInfo(MultipartFile file) {
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null) {
                throw new IllegalArgumentException("无效的图片文件");
            }
            
            return ImageInfo.builder()
                    .width(image.getWidth())
                    .height(image.getHeight())
                    .format(getImageFormat(file.getOriginalFilename()))
                    .size(file.getSize())
                    .filename(file.getOriginalFilename())
                    .build();
                    
        } catch (IOException e) {
            log.error("获取图片信息失败", e);
            throw new RuntimeException("获取图片信息失败", e);
        }
    }
    
    /**
     * 计算新的尺寸（保持宽高比）
     * @param originalWidth 原始宽度
     * @param originalHeight 原始高度
     * @param maxWidth 最大宽度
     * @param maxHeight 最大高度
     * @return 新的尺寸
     */
    private static Dimension calculateNewSize(int originalWidth, int originalHeight, int maxWidth, int maxHeight) {
        if (originalWidth <= maxWidth && originalHeight <= maxHeight) {
            return new Dimension(originalWidth, originalHeight);
        }
        
        double scaleX = (double) maxWidth / originalWidth;
        double scaleY = (double) maxHeight / originalHeight;
        double scale = Math.min(scaleX, scaleY);
        
        int newWidth = (int) (originalWidth * scale);
        int newHeight = (int) (originalHeight * scale);
        
        return new Dimension(newWidth, newHeight);
    }
    
    /**
     * 获取图片格式
     * @param filename 文件名
     * @return 图片格式
     */
    private static String getImageFormat(String filename) {
        if (filename == null) {
            return "jpg";
        }
        
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex == -1) {
            return "jpg";
        }
        
        return filename.substring(dotIndex + 1).toLowerCase();
    }
    
    /**
     * 图片信息类
     */
    public static class ImageInfo {
        private int width;
        private int height;
        private String format;
        private long size;
        private String filename;
        
        public static ImageInfoBuilder builder() {
            return new ImageInfoBuilder();
        }
        
        // Getters
        public int getWidth() { return width; }
        public int getHeight() { return height; }
        public String getFormat() { return format; }
        public long getSize() { return size; }
        public String getFilename() { return filename; }
        
        // Builder类
        public static class ImageInfoBuilder {
            private int width;
            private int height;
            private String format;
            private long size;
            private String filename;
            
            public ImageInfoBuilder width(int width) {
                this.width = width;
                return this;
            }
            
            public ImageInfoBuilder height(int height) {
                this.height = height;
                return this;
            }
            
            public ImageInfoBuilder format(String format) {
                this.format = format;
                return this;
            }
            
            public ImageInfoBuilder size(long size) {
                this.size = size;
                return this;
            }
            
            public ImageInfoBuilder filename(String filename) {
                this.filename = filename;
                return this;
            }
            
            public ImageInfo build() {
                ImageInfo info = new ImageInfo();
                info.width = this.width;
                info.height = this.height;
                info.format = this.format;
                info.size = this.size;
                info.filename = this.filename;
                return info;
            }
        }
    }
} 