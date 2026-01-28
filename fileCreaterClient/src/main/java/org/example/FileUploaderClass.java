package org.example;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.File;
import java.util.Scanner;

public class FileUploaderClass {

    public static void sendFile(String endpoint, File uploadFile, String apiToken) throws Exception {

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpPost httpPost = new HttpPost(endpoint);

            // REST Authentication Header
            httpPost.setHeader("API-Key", apiToken);

            // Multipart File Body
            httpPost.setEntity(
                    MultipartEntityBuilder.create()
                            .addBinaryBody("file", uploadFile)
                            .build()
            );

            HttpResponse serverResponse = httpClient.execute(httpPost);
            displayResponse(serverResponse);
        }
    }

    private static void displayResponse(HttpResponse response) throws Exception {
        System.out.println("Status: " + response.getStatusLine());

        try (Scanner scanner = new Scanner(response.getEntity().getContent())) {
            while (scanner.hasNextLine()) {
                System.out.println(scanner.nextLine());
            }
        }
    }
}
