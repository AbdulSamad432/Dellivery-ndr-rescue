
package com.dellivery.ndrrescue.conversation.language;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LanguageDetectorTest {

    private final LanguageDetector detector = new LanguageDetector();

    @Test
    void detectsEnglish() {
        assertEquals(
                CustomerLanguage.ENGLISH,
                detector.detect("Please deliver my order tomorrow")
        );
    }

    @Test
    void detectsHindi() {
        assertEquals(
                CustomerLanguage.HINDI,
                detector.detect("मुझे कल डिलीवरी चाहिए")
        );
    }

    @Test
    void detectsHinglish() {
        assertEquals(
                CustomerLanguage.HINGLISH,
                detector.detect("Kal delivery kar dena")
        );
    }

    @Test
    void detectsTamil() {
        assertEquals(
                CustomerLanguage.TAMIL,
                detector.detect("நாளை டெலிவரி செய்யுங்கள்")
        );
    }

    @Test
    void returnsUnknownForNullMessage() {
        assertEquals(
                CustomerLanguage.UNKNOWN,
                detector.detect(null)
        );
    }

    @Test
    void returnsUnknownForBlankMessage() {
        assertEquals(
                CustomerLanguage.UNKNOWN,
                detector.detect("   ")
        );
    }

    @Test
    void doesNotClassifyOrdinaryEnglishAsHinglish() {
        assertEquals(
                CustomerLanguage.ENGLISH,
                detector.detect("Delivery is delayed, please help")
        );
    }

    @Test
    void stillDetectsHinglishWithoutDeliveryKeyword() {
        assertEquals(
                CustomerLanguage.HINGLISH,
                detector.detect("Kal mera order bhej dena")
        );
    }
}
