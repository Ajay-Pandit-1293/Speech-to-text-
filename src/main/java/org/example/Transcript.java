package org.example;

import java.util.List;
//

public class Transcript {
    private String audio_url;
    private List<String> speech_models;
    private String language_code;
    private String status;
    private String text;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    private  String id;

    public void setAudio_url(String audio_url) {
        this.audio_url = audio_url;
    }

    public void setSpeech_models(List<String> speech_models) {
        this.speech_models = speech_models;
    }

    public void setLanguage_code(String language_code) {
        this.language_code = language_code;
    }



}
