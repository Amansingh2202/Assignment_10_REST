package org.example;

import java.io.File;

public class ClientTestRunner {

    public static void main(String[] args) throws Exception {

        String filePath = "C:\\Users\\Axeno\\Desktop\\fileCreaterClient\\src\\main\\java\\org\\example\\sample.json";
        File uploadFile = new File(filePath);

        String apiKey = "789singhaman@gmail.com";
        String serviceUrl = "http://localhost:8080/fileCreater/createfile";

        FileUploaderClass.sendFile(serviceUrl, uploadFile, apiKey);
    }
}
