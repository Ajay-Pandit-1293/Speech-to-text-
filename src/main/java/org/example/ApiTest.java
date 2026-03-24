package org.example;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpRequest;
import java.net.http.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ApiTest {

    public static void main(String[] args) throws URISyntaxException, IOException, InterruptedException {

//
        String API = System.getenv("API_KEY");
        HttpClient httpClient = HttpClient.newHttpClient();
        Gson gson = new Gson();

        byte[] audioBytes = Files.readAllBytes(
                Path.of("C:/Users/ajayp/Downloads/AssemblyTestApi.mp4")
        );

        HttpRequest uploadRequest = HttpRequest.newBuilder()
                .uri(new URI("https://api.assemblyai.com/v2/upload"))
                .header("Authorization", API)
                .POST(HttpRequest.BodyPublishers.ofByteArray(audioBytes))
                .build();

        HttpResponse<String> uploadResponse =
                httpClient.send(uploadRequest, HttpResponse.BodyHandlers.ofString());

        System.out.println("Upload Response:");
        System.out.println(uploadResponse.body());

        // Extract upload_url
        UploadResponse uploadData =
                gson.fromJson(uploadResponse.body(), UploadResponse.class);

        String uploadUrl = uploadData.getUpload_url();

        Transcript transcript = new Transcript();
        transcript.setAudio_url(uploadUrl);
        transcript.setSpeech_models(List.of("universal-2"));
        transcript.setLanguage_code("en");

        String jsonRequest = gson.toJson(transcript);

        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(new URI("https://api.assemblyai.com/v2/transcript"))
                .header("Authorization", API)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonRequest))
                .build();

        HttpResponse<String> postResponse =
                httpClient.send(postRequest, HttpResponse.BodyHandlers.ofString());

        transcript = gson.fromJson(postResponse.body(), Transcript.class);

        System.out.println("Transcript ID: " + transcript.getId());

        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(new URI("https://api.assemblyai.com/v2/transcript/" + transcript.getId()))
                .header("Authorization", API)
                .build();

        while (true) {

            HttpResponse<String> getResponse =
                    httpClient.send(getRequest, HttpResponse.BodyHandlers.ofString());

            transcript = gson.fromJson(getResponse.body(), Transcript.class);

            if ("completed".equals(transcript.getStatus()) ||
                    "error".equals(transcript.getStatus())) {
                break;
            }

            System.out.println("Processing...");
            Thread.sleep(2000);
        }

        System.out.println("Transcription Completed!");
        System.out.println("The Text from your file is ---- ");
        System.out.println(transcript.getText());
    }
}
