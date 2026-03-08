package com.roger.blogspring.util;

import com.roger.blogspring.constant.ImagePath;
import com.roger.blogspring.dto.ImageDto;
import com.roger.blogspring.exception.UserException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;


public class ImageUtil {
    private static final String BASE_PATH = "D:\\java\\idea-projects\\BlogSpring\\src\\main\\resources\\static\\images\\";

    private static final Logger LOGGER = LoggerFactory.getLogger(ImageUtil.class);
    public static String save(MultipartFile avatar) {
        if (avatar.isEmpty()) {
            throw new UserException("图片不能为空");
        }
        String contentType = avatar.getContentType();
        String suffix = contentType.substring(contentType.indexOf("/") + 1);
        String fileName = UUID.randomUUID().toString() + "." + suffix;
        Path path = Paths.get(BASE_PATH + fileName);
        try (FileOutputStream writer = new FileOutputStream(path.toFile())) {
            writer.write(avatar.getBytes());
        } catch (IOException e) {
//            System.err.println("保存图片失败" + e.getMessage());
            LOGGER.error("保存图片失败：{}",e.getMessage());
            throw new UserException("保存图片失败" + e.getMessage());
        }
        return fileName;
    }

    public static String upload(String base64Avatar, ImagePath imagePath) {
        if (base64Avatar.isEmpty()) {
            throw new UserException("图片不能为空");
        }
        String suffix = base64Avatar.substring(base64Avatar.indexOf("/") + 1, base64Avatar.indexOf(";"));
        String fileName = UUID.randomUUID().toString() + "." + suffix;
        Path directoryPath = Paths.get(BASE_PATH + imagePath.getPath());
        Path path = directoryPath.resolve(fileName);

        // 确保目录存在
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
//            System.err.println("创建目录失败: " + directoryPath.toString());
            LOGGER.error("创建目录失败：{}",directoryPath.toString());
            throw new UserException("创建目录失败: " + e.getMessage());
        }

        try (FileOutputStream writer = new FileOutputStream(path.toFile())) {
            byte[] bytes = Base64.getDecoder().decode(base64Avatar.substring(base64Avatar.indexOf(",") + 1));
            writer.write(bytes);
        } catch (IOException e) {
            LOGGER.error("保存图片失败：{}",e.getMessage());
//            System.err.println("保存图片失败" + e.getMessage());
            throw new UserException("保存图片失败" + e.getMessage());
        }
        return fileName;
    }

    public static String getBase64(String fileName, ImagePath imagePath) {
        if (fileName == null || fileName.isEmpty()) {
            throw new UserException("图片名不能为空");
        }
        Path path = Paths.get(BASE_PATH + imagePath.getPath() + fileName);
        try {
            String suffix = fileName.substring(fileName.lastIndexOf(".") + 1);
            byte[] bytes = Files.readAllBytes(path);
            String base64 = Base64.getEncoder().encodeToString(bytes);
            return "data:image/" + suffix + ";base64," + base64;
        } catch (IOException e) {
            LOGGER.error("读取图片失败：{}",e.getMessage());
//            System.err.println("读取图片失败" + e.getMessage());
            path = Paths.get(BASE_PATH + ImagePath.ERROR_IMAGE.getPath());
            try {
                byte[] bytes = Files.readAllBytes(path);
                String base64 = Base64.getEncoder().encodeToString(bytes);
                return "data:image/png;base64," + base64;
            }catch (Exception e1){
                LOGGER.error("读取默认错误图片失败：{}",e1.getMessage());
//                System.err.println("读取默认错误图片失败: " + e1.getMessage());
                return null;
            }
        }
    }

    public static void delete(String fileName, ImagePath imagePath) {
        if (fileName == null || fileName.isEmpty()) {
            throw new UserException("图片名不能为空");
        }
        Path path = Paths.get(BASE_PATH + imagePath.getPath() + fileName);
        try {
            Files.delete(path);
            System.out.println("删除文件成功: " + fileName);
        } catch (IOException e) {
            System.err.println("删除图片失败" + e.getMessage());
            // 不需要抛出异常
        }
    }


    public static void main(String[] args) throws IOException {
        int size = 1024;
        byte[] bytes = new byte[size];
        IntStream.range(0, size)
                .forEach(i -> bytes[i] = (byte) i);


//        ImageDto image = new ImageDto("test",bytes,"image/png");
//        System.out.println(image.getBytes());
//        String fileName = save(image);
//        System.out.println(fileName);


//        String base64Str = "data:image/png;base64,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";
//        String filename = ImageUtil.upload(base64Str, ImagePath.ARTICLE_COVER_IMAGE);
//        System.out.println("filename = " + filename);
//        String base64 = ImageUtil.getBase64(filename, ImagePath.ARTICLE_COVER_IMAGE);
//        System.out.println("base64 = " + base64);
//        String b1 = "data:image/png;base64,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";
//
//        System.out.println(base64Str.equals(b1));

        System.out.println(ImageUtil.getBase64("3a00ed01-d02d-4b94-b2d6-144d2b492965.png",ImagePath.USER_AVATAR_IMAGE));
//        delete("209de155-f45f-4242-9626-68dc425e5894.png",ImagePath.USER_AVATAR_IMAGE);
    }
}
