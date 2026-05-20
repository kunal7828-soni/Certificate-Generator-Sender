package com.certifyflow.utils;

import java.io.*;
import java.nio.file.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


public class ExportUtils {

    /**
     * Zips a directory containing all generated certificates into a single zip file.
     *
     * @param sourceDirPath The directory containing files to zip.
     * @param zipFilePath   The output zip file path.
     * @throws IOException If zipping fails.
     */
    public static void zipDirectory(String sourceDirPath, String zipFilePath) throws IOException {
        Path zipPath = Files.createFile(Paths.get(zipFilePath));
        
        try (ZipOutputStream zs = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            Path pp = Paths.get(sourceDirPath);
            Files.walk(pp)
                 .filter(path -> !Files.isDirectory(path))
                 .forEach(path -> {
                     ZipEntry zipEntry = new ZipEntry(pp.relativize(path).toString());
                     try {
                         zs.putNextEntry(zipEntry);
                         Files.copy(path, zs);
                         zs.closeEntry();
                     } catch (IOException e) {
                         System.err.println("Failed to zip file: " + path.toString());
                     }
                 });
        }
    }
}
