package com.dellivery.ndrrescue.conversation.language;

import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class LanguageDetector {

    private static final Set<String> HINGLISH_MARKERS = Set.of(
            "hai",
            "hain",
            "ho",
            "hu",
            "hun",
            "nahi",
            "nahin",
            "nhi",
            "haan",
            "han",
            "mera",
            "meri",
            "mere",
            "mujhe",
            "mujhko",
            "aap",
            "ap",
            "kar",
            "karo",
            "kijiye",
            "chahiye",
            "kal",
            "aaj",
            "abhi",
            "ghar",
            "pata",
            "bhejo",
            "bhej",
            "dobara",
            "mat",
            "theek",
            "thik",
            "kripya",
            "ji"
    );

    public CustomerLanguage detect(String message) {

        if (message == null || message.isBlank()) {
            return CustomerLanguage.UNKNOWN;
        }

        String normalized = message.trim().toLowerCase(Locale.ROOT);

        int devanagariCount = 0;
        int tamilCount = 0;
        int latinCount = 0;

        for (int i = 0; i < normalized.length(); i++) {

            char character = normalized.charAt(i);

            if (isDevanagari(character)) {
                devanagariCount++;
            } else if (isTamil(character)) {
                tamilCount++;
            } else if (isLatin(character)) {
                latinCount++;
            }
        }

        // Native scripts provide the strongest initial signal.
        if (tamilCount > 0 && tamilCount >= devanagariCount) {
            return CustomerLanguage.TAMIL;
        }

        if (devanagariCount > 0) {
            return CustomerLanguage.HINDI;
        }

        // Detect Hindi written using the Latin alphabet.
        if (latinCount > 0 && containsHinglishMarker(normalized)) {
            return CustomerLanguage.HINGLISH;
        }

        if (latinCount > 0) {
            return CustomerLanguage.ENGLISH;
        }

        return CustomerLanguage.UNKNOWN;
    }

    private boolean containsHinglishMarker(String message) {

        String[] words = message.split("[^a-z]+");

        for (String word : words) {

            if (HINGLISH_MARKERS.contains(word)) {
                return true;
            }
        }

        return false;
    }

    private boolean isDevanagari(char character) {
        return character >= '\u0900' && character <= '\u097F';
    }

    private boolean isTamil(char character) {
        return character >= '\u0B80' && character <= '\u0BFF';
    }

    private boolean isLatin(char character) {
        return (character >= 'a' && character <= 'z')
                || (character >= 'A' && character <= 'Z');
    }
}