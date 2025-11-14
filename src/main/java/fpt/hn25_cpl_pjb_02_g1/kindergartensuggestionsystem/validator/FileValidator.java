package fpt.hn25_cpl_pjb_02_g1.kindergartensuggestionsystem.validator;

import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class FileValidator {

    //Max file size (5MB)
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    //Allowed iamge extensions
    private static final List<String> ALLOW_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif");

    public static void validateImage(MultipartFile image) throws IllegalArgumentException {
        //Check file size
        if (image.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds the maximum allowed size of 5MB.");
        }

        //Check file extension
        String fileExtension = getFileExtension(Objects.requireNonNull(image.getOriginalFilename()));
        if (!ALLOW_EXTENSIONS.contains(fileExtension.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file type. Only JPG, JPEG, PNG, and GIF files are allowed.");
        }
    }

    public static String getFileExtension(String fileName) {
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}