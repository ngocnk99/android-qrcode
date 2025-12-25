package com.fastscan.qrcode.language;

public class Language {
    private String code;        // en, vi, ...
    private String name;        // English, Tiếng Việt, ...
    private String localName;   // English, Vietnamese, ...

    public Language(String code, String name, String localName) {
        this.code = code;
        this.name = name;
        this.localName = localName;
    }

    // Getters
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getLocalName() { return localName; }
}