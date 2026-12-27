
package com.dellivery.ndrrescue.conversation.intent;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.dellivery.ndrrescue.conversation.language.CustomerLanguage;
import com.dellivery.ndrrescue.conversation.language.LanguageDetector;

@Component
public class IntentExtractor {

    private static final Pattern PINCODE_PATTERN =
            Pattern.compile("(?<!\\d)(\\d{6})(?!\\d)");

    private static final Pattern DATE_PATTERN =
            Pattern.compile("(?<!\\d)(\\d{4}-\\d{2}-\\d{2}|\\d{2}/\\d{2}/\\d{4})(?!\\d)");

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final LanguageDetector languageDetector;

    public IntentExtractor(LanguageDetector languageDetector) {
        this.languageDetector = languageDetector;
    }

    public ExtractedCustomerIntent extract(String message) {

        if (message == null || message.isBlank()) {
            return new ExtractedCustomerIntent(
                    CustomerIntent.UNKNOWN,
                    CustomerLanguage.UNKNOWN,
                    null,
                    null,
                    null,
                    false
            );
        }

        String normalized = normalize(message);

        CustomerLanguage language = languageDetector.detect(message);

        String pincode = extractPincode(normalized);
        String deliverySlot = extractDeliverySlot(normalized);
        LocalDate deliveryDate = extractDeliveryDate(normalized);

        CustomerIntent intent = detectIntent(normalized);

        boolean explicitConfirmation =
                isExplicitConfirmation(normalized);

        return new ExtractedCustomerIntent(
                intent,
                language,
                pincode,
                deliverySlot,
                deliveryDate,
                explicitConfirmation
        );
    }

    private CustomerIntent detectIntent(String message) {

        // 1. Opt-out always receives the highest priority.
        if (containsAny(message,
                "stop",
                "unsubscribe",
                "do not message",
                "don't message",
                "dont message",
                "stop messaging",
                "band karo",
                "band kar do",
                "message mat karo",
                "msg mat karo",
                "mujhe message mat bhejo",
                "aage message mat bhejna",
                "बंद करो",
                "मैसेज मत भेजो",
                "संदेश मत भेजो",
                "நிறுத்து",
                "நிறுத்துங்கள்",
                "செய்தி அனுப்பாதீர்கள்",
                "இனி செய்தி வேண்டாம்"
        )) {
            return CustomerIntent.OPT_OUT;
        }

        // 2. Explicit order denial.
        if (containsAny(message,
                "i never ordered",
                "never placed this order",
                "i didn't order",
                "i did not order",
                "not my order",
                "this is not my order",
                "maine order nahi kiya",
                "maine order nahin kiya",
                "ye mera order nahi hai",
                "ye mera order nahin hai",
                "मेरा ऑर्डर नहीं है",
                "मैंने ऑर्डर नहीं किया",
                "நான் ஆர்டர் செய்யவில்லை",
                "இது என் ஆர்டர் இல்லை"
        )) {
            return CustomerIntent.DENY_ORDER;
        }

        // 3. Refusal to accept delivery.
        if (containsAny(message,
                "i refuse",
                "i don't want this order",
                "i dont want this order",
                "cancel this order",
                "return this order",
                "do not deliver",
                "don't deliver",
                "dont deliver",
                "nahi chahiye",
                "nahi lena",
                "nahin lena",
                "mat bhejo",
                "order nahi chahiye",
                "order nahin chahiye",
                "मुझे नहीं चाहिए",
                "नहीं लेना",
                "ऑर्डर नहीं चाहिए",
                "வாங்க விரும்பவில்லை",
                "எனக்கு வேண்டாம்",
                "டெலிவரி வேண்டாம்"
        )) {
            return CustomerIntent.REFUSE_DELIVERY;
        }

        // 4. Abuse or clearly hostile language.
        if (containsAny(message,
                "abusive",
                "idiot",
                "stupid",
                "shut up",
                "get lost",
                "go to hell",
                "useless people",
                "bakwas",
                "pagal",
                "bewakoof",
                "बकवास",
                "पागल",
                "முட்டாள்"
        )) {
            return CustomerIntent.ABUSIVE_OR_ANGRY;
        }

        // 5. Pincode information.
        if (extractPincode(message) != null
                && containsAny(message,
                "pincode",
                "pin code",
                "postal code",
                "zip code",
                "पिनकोड",
                "पिन कोड",
                "அஞ்சல் குறியீடு"
        )) {
            return CustomerIntent.PROVIDE_PINCODE;
        }

        // 6. Prepaid/payment request.
        if (containsAny(message,
                "pay online",
                "online payment",
                "prepaid",
                "payment link",
                "send payment link",
                "upi",
                "online pay kar",
                "online payment karna",
                "online paise",
                "advance payment",
                "ऑनलाइन पेमेंट",
                "प्रीपेड",
                "पेमेंट लिंक",
                "ஆன்லைனில் பணம்",
                "பணம் செலுத்த",
                "பேமெண்ட் லிங்க்"
        )) {
            return CustomerIntent.REQUEST_PREPAID;
        }

        // 7. Landmark information.
        if (containsAny(message,
                "landmark",
                "near ",
                "opposite ",
                "behind ",
                "next to ",
                "beside ",
                "landmark hai",
                "ghar ke paas",
                "पास में",
                "அருகில்",
                "அடையாளம்"
        )) {
            return CustomerIntent.PROVIDE_LANDMARK;
        }

        // 8. Address information.
        if (containsAny(message,
                "address is",
                "my address",
                "flat number",
                "house number",
                "building number",
                "mera address",
                "pata hai",
                "पता यह है",
                "मेरा पता",
                "मकान नंबर",
                "फ्लैट नंबर",
                "முகவரி",
                "என் முகவரி"
        )) {
            return CustomerIntent.PROVIDE_ADDRESS;
        }

        // 9. Explicit reattempt request.
        // A delivery request accompanied by a date is a reattempt request.
        // A slot preference without a delivery date is not sufficient.
        if (containsAny(message,
                "deliver again",
                "redeliver",
                "reattempt",
                "try again",
                "another delivery attempt",
                "please deliver again",
                "please try delivery again",
                "kal delivery",
                "kal bhej",
                "dobara delivery",
                "phir se delivery",
                "delivery kar dena",
                "डिलीवरी दोबारा",
                "फिर से भेज",
                "कल भेज देना",
                "मुझे कल डिलीवरी चाहिए",
                "कल डिलीवरी चाहिए",
                "நாளை டெலிவரி",
                "மீண்டும் டெலிவரி",
                "மறுபடியும் அனுப்புங்கள்"
        )) {
            return CustomerIntent.REQUEST_REATTEMPT;
        }

        // English date-based delivery requests.
        // Examples:
        // "Please deliver tomorrow"
        // "Please deliver tomorrow afternoon"
        // "Please deliver the day after tomorrow"
        if (extractDeliveryDate(message) != null
                && containsAny(message,
                "please deliver",
                "deliver tomorrow",
                "deliver today",
                "delivery tomorrow",
                "please send"
        )) {
            return CustomerIntent.REQUEST_REATTEMPT;
        }

        // 10. Delivery slot preference.
        if (containsAny(message,
                "morning",
                "afternoon",
                "evening",
                "subah",
                "dopahar",
                "shaam",
                "सुबह",
                "दोपहर",
                "शाम",
                "காலை",
                "மதியம்",
                "மாலை"
        )) {
            return CustomerIntent.SELECT_DELIVERY_SLOT;
        }

        // 11. Delivery date preference.
        if (extractDeliveryDate(message) != null) {
            return CustomerIntent.SELECT_DELIVERY_DATE;
        }

        // 12. Delivery status questions.
        if (containsAny(message,
                "where is my order",
                "where is my parcel",
                "delivery status",
                "order status",
                "when will it arrive",
                "mera order kahan",
                "order kahan hai",
                "delivery kab",
                "मेरा ऑर्डर कहाँ",
                "ऑर्डर कहाँ है",
                "डिलीवरी कब",
                "என் ஆர்டர் எங்கே",
                "எப்போது வரும்",
                "டெலிவரி நிலை"
        )) {
            return CustomerIntent.ASK_DELIVERY_STATUS;
        }

        // 13. Greetings.
        if (containsAny(message,
                "hello",
                "hi",
                "hey",
                "good morning",
                "good evening",
                "namaste",
                "namaskar",
                "नमस्ते",
                "नमस्कार",
                "வணக்கம்"
        )) {
            return CustomerIntent.GREETING;
        }

        // 14. Off-topic requests.
        if (containsAny(message,
                "weather",
                "politics",
                "stock market",
                "movie recommendation",
                "tell me a joke",
                "cricket score"
        )) {
            return CustomerIntent.OFF_TOPIC;
        }

        return CustomerIntent.UNKNOWN;
    }

    private String extractPincode(String message) {

        Matcher matcher = PINCODE_PATTERN.matcher(message);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }

    private String extractDeliverySlot(String message) {

        if (containsAny(message,
                "morning",
                "subah",
                "सुबह",
                "காலை"
        )) {
            return "MORNING";
        }

        if (containsAny(message,
                "afternoon",
                "dopahar",
                "दोपहर",
                "மதியம்"
        )) {
            return "AFTERNOON";
        }

        if (containsAny(message,
                "evening",
                "shaam",
                "शाम",
                "மாலை"
        )) {
            return "EVENING";
        }

        return null;
    }

    private LocalDate extractDeliveryDate(String message) {

        LocalDate today = LocalDate.now(INDIA_ZONE);

        if (containsAny(message, "day after tomorrow")) {
            return today.plusDays(2);
        }

        if (containsAny(message, "tomorrow")) {
            return today.plusDays(1);
        }

        if (containsAny(message, "today")) {
            return today;
        }

        // Hindi "kal" is interpreted as tomorrow only when
        // the message also contains delivery-related context.
        if (containsAny(message, "कल")
                && containsAny(message,
                "डिलीवरी",
                "भेज",
                "डिलिवरी"
        )) {
            return today.plusDays(1);
        }

        // Tamil tomorrow.
        if (containsAny(message, "நாளை")) {
            return today.plusDays(1);
        }

        // Hinglish "kal" is ambiguous on its own.
        // Interpret it as tomorrow only with delivery context.
        if (containsAny(message, "kal")
                && containsAny(message,
                "delivery",
                "bhej",
                "deliver"
        )) {
            return today.plusDays(1);
        }

        Matcher matcher = DATE_PATTERN.matcher(message);

        if (matcher.find()) {

            String dateText = matcher.group(1);

            try {

                if (dateText.contains("-")) {
                    return LocalDate.parse(
                            dateText,
                            DateTimeFormatter.ISO_LOCAL_DATE
                                    .withResolverStyle(ResolverStyle.STRICT)
                    );
                }

                return LocalDate.parse(
                        dateText,
                        DateTimeFormatter.ofPattern("dd/MM/uuuu")
                                .withResolverStyle(ResolverStyle.STRICT)
                );

            } catch (DateTimeParseException exception) {
                return null;
            }
        }

        return null;
    }

    private boolean isExplicitConfirmation(String message) {

        return containsAny(message,
                "yes",
                "confirm",
                "confirmed",
                "i confirm",
                "please proceed",
                "go ahead",
                "haan",
                "han",
                "bilkul",
                "theek hai",
                "ठीक है",
                "हाँ",
                "पक्का",
                "ஆம்",
                "சரி",
                "உறுதி"
        );
    }

    private boolean containsAny(String message, String... phrases) {

        for (String phrase : phrases) {

            if (containsPhrase(message, phrase)) {
                return true;
            }
        }

        return false;
    }

    private boolean containsPhrase(String message, String phrase) {

        String normalizedPhrase = normalize(phrase);

        if (normalizedPhrase.isBlank()) {
            return false;
        }

        // Word boundaries for Latin phrases.
        if (normalizedPhrase.matches("[a-z0-9 ]+")) {

            String expression = "(?<![a-z0-9])"
                    + Pattern.quote(normalizedPhrase)
                    + "(?![a-z0-9])";

            return Pattern.compile(expression).matcher(message).find();
        }

        // Unicode phrase matching for Hindi and Tamil.
        return message.contains(normalizedPhrase);
    }

    private String normalize(String message) {

        return message
                .trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }
}
