package com.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.*;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@MultipartConfig
public class FileCreater extends HttpServlet {

    private static final String SECRET_KEY = "789singhaman@gmail.com";
    private static final String BASE_UPLOAD_PATH = "C:\\Users\\Axeno\\Desktop\\file_bucket";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!validateClient(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().println("Access Denied: Invalid API Key");
            return;
        }

        Part uploadedPart = request.getPart("file");
        if (uploadedPart == null || uploadedPart.getSize() == 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("File part missing in request");
            return;
        }

        // IMPORTANT: getSubmittedFileName() instead of getName()
        String originalFileName = Paths.get(uploadedPart.getSubmittedFileName())
                .getFileName().toString();

        File targetDirectory = new File(BASE_UPLOAD_PATH);
        if (!targetDirectory.exists()) {
            targetDirectory.mkdirs();
        }

        File destinationFile = generateUniqueFile(targetDirectory, originalFileName);

        saveFileToDisk(uploadedPart, destinationFile);

        response.getWriter().println("Upload successful. Saved as: " + destinationFile.getName());
    }

    private boolean validateClient(HttpServletRequest request) {
        String receivedKey = request.getHeader("API-Key");
        return SECRET_KEY.equals(receivedKey);
    }

    private void saveFileToDisk(Part filePart, File targetFile) throws IOException {
        try (InputStream inputStream = filePart.getInputStream();
             FileOutputStream outputStream = new FileOutputStream(targetFile)) {

            byte[] chunk = new byte[8192];
            int count;
            while ((count = inputStream.read(chunk)) != -1) {
                outputStream.write(chunk, 0, count);
            }
        }
    }

    private File generateUniqueFile(File folder, String fileName) {

        File file = new File(folder, fileName);
        if (!file.exists()) {
            return file;
        }

        String baseName = fileName.contains(".")
                ? fileName.substring(0, fileName.lastIndexOf('.'))
                : fileName;

        String extension = fileName.contains(".")
                ? fileName.substring(fileName.lastIndexOf('.'))
                : "";

        String timeStamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        return new File(folder, baseName + "_" + timeStamp + extension);
    }
}
