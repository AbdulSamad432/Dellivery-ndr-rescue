package com.dellivery.ndrrescue.conversation.language;

public enum CustomerLanguage {

    ENGLISH("en"),
    HINDI("hi"),
    HINGLISH("hinglish"),
    TAMIL("ta"),
    UNKNOWN("unknown");

    private final String code;

    CustomerLanguage(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}