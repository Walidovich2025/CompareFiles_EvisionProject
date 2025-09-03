package com.example.evision.util;
import lombok.experimental.UtilityClass;

import java.nio.file.Files;
import java.nio.file.Path;

@UtilityClass
public class FileValidation {

     public void validateSourceFile(Path filePath) {
        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("Source file does not exist: " + filePath);
        }
        if (!Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("Source path is not a regular file: " + filePath);
        }
        if (!Files.isReadable(filePath)) {
            throw new IllegalArgumentException("Source file is not readable: " + filePath);
        }
    }

    public void validatePoolDirectory(Path directoryPath) {
        if (!Files.exists(directoryPath)) {
            throw new IllegalArgumentException("Pool directory does not exist: " + directoryPath);
        }
        if (!Files.isDirectory(directoryPath)) {
            throw new IllegalArgumentException("Pool path is not a directory: " + directoryPath);
        }
        if (!Files.isReadable(directoryPath)) {
            throw new IllegalArgumentException("Pool directory is not readable: " + directoryPath);
        }
    }

}
