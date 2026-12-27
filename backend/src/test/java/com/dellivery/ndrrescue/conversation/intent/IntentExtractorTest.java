package com.dellivery.ndrrescue.conversation.intent;

import org.junit.jupiter.api.Test;

import com.dellivery.ndrrescue.conversation.language.CustomerLanguage;
import com.dellivery.ndrrescue.conversation.language.LanguageDetector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntentExtractorTest {

    private final IntentExtractor extractor
            = new IntentExtractor(new LanguageDetector());

    @Test
    void detectsReattemptRequestInEnglish() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver tomorrow");

        assertEquals(CustomerIntent.REQUEST_REATTEMPT, result.intent());
        assertEquals(CustomerLanguage.ENGLISH, result.language());
    }

    @Test
    void detectsReattemptRequestInHindi() {

        ExtractedCustomerIntent result
                = extractor.extract("मुझे कल डिलीवरी चाहिए");

        assertEquals(CustomerIntent.REQUEST_REATTEMPT, result.intent());
        assertEquals(CustomerLanguage.HINDI, result.language());
    }

    @Test
    void detectsReattemptRequestInHinglish() {

        ExtractedCustomerIntent result
                = extractor.extract("Kal delivery kar dena");

        assertEquals(CustomerIntent.REQUEST_REATTEMPT, result.intent());
        assertEquals(CustomerLanguage.HINGLISH, result.language());
    }

    @Test
    void detectsReattemptRequestInTamil() {

        ExtractedCustomerIntent result
                = extractor.extract("நாளை டெலிவரி செய்யுங்கள்");

        assertEquals(CustomerIntent.REQUEST_REATTEMPT, result.intent());
        assertEquals(CustomerLanguage.TAMIL, result.language());
    }

    @Test
    void detectsOptOut() {

        ExtractedCustomerIntent result
                = extractor.extract("STOP messaging me");

        assertEquals(CustomerIntent.OPT_OUT, result.intent());
    }

    @Test
    void optOutHasPriorityOverReattempt() {

        ExtractedCustomerIntent result
                = extractor.extract("STOP messaging me, please deliver tomorrow");

        assertEquals(CustomerIntent.OPT_OUT, result.intent());
    }

    @Test
    void distinguishesOrderDenialFromRefusal() {

        ExtractedCustomerIntent denial
                = extractor.extract("I never ordered this");

        ExtractedCustomerIntent refusal
                = extractor.extract("I don't want this order");

        assertEquals(CustomerIntent.DENY_ORDER, denial.intent());
        assertEquals(CustomerIntent.REFUSE_DELIVERY, refusal.intent());
    }

    @Test
    void detectsPrepaidRequest() {

        ExtractedCustomerIntent result
                = extractor.extract("Please send me a payment link");

        assertEquals(CustomerIntent.REQUEST_PREPAID, result.intent());
    }

    @Test
    void extractsSixDigitPincode() {

        ExtractedCustomerIntent result
                = extractor.extract("My new pincode is 400013");

        assertEquals("400013", result.pincode());
        assertEquals(CustomerIntent.PROVIDE_PINCODE, result.intent());
    }

    @Test
    void doesNotExtractFiveDigitNumberAsPincode() {

        ExtractedCustomerIntent result
                = extractor.extract("My pincode is 40001");

        assertNull(result.pincode());
    }

    @Test
    void extractsMorningSlot() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver in the morning");

        assertEquals("MORNING", result.deliverySlot());
        assertEquals(CustomerIntent.SELECT_DELIVERY_SLOT, result.intent());
    }

    @Test
    void extractsEveningSlot() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver in the evening");

        assertEquals("EVENING", result.deliverySlot());
    }

    @Test
    void detectsExplicitConfirmation() {

        ExtractedCustomerIntent result
                = extractor.extract("Yes, please deliver tomorrow");

        assertTrue(result.explicitConfirmation());
    }

    @Test
    void ordinaryReattemptRequestIsNotExplicitConfirmation() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver tomorrow");

        assertFalse(result.explicitConfirmation());
    }

    @Test
    void emptyMessageReturnsUnknown() {

        ExtractedCustomerIntent result = extractor.extract("");

        assertEquals(CustomerIntent.UNKNOWN, result.intent());
        assertEquals(CustomerLanguage.UNKNOWN, result.language());
        assertNull(result.pincode());
        assertNull(result.deliverySlot());
        assertFalse(result.explicitConfirmation());
    }

    @Test
    void detectsDeliveryStatusQuestion() {

        ExtractedCustomerIntent result
                = extractor.extract("Where is my order?");

        assertEquals(CustomerIntent.ASK_DELIVERY_STATUS, result.intent());
    }

    @Test
    void extractsTomorrowDate() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver tomorrow");

        assertEquals(
                java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")).plusDays(1),
                result.deliveryDate()
        );

        assertEquals(CustomerIntent.REQUEST_REATTEMPT, result.intent());
    }

    @Test
    void extractsDayAfterTomorrow() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver the day after tomorrow");

        assertEquals(
                java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")).plusDays(2),
                result.deliveryDate()
        );
    }

    @Test
    void extractsIsoDate() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver on 2027-01-02");

        assertEquals(
                java.time.LocalDate.of(2027, 1, 2),
                result.deliveryDate()
        );
    }

    @Test
    void extractsDateInDayMonthYearFormat() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver on 02/01/2027");

        assertEquals(
                java.time.LocalDate.of(2027, 1, 2),
                result.deliveryDate()
        );
    }

    @Test
    void rejectsInvalidCalendarDate() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver on 31/02/2027");

        assertNull(result.deliveryDate());
    }

    @Test
    void extractsReattemptAndAfternoonSlotTogether() {

        ExtractedCustomerIntent result
                = extractor.extract("Please deliver tomorrow afternoon");

        assertEquals(CustomerIntent.REQUEST_REATTEMPT, result.intent());
        assertEquals("AFTERNOON", result.deliverySlot());

        assertEquals(
                java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")).plusDays(1),
                result.deliveryDate()
        );
    }

    @Test
    void detectsLandmarkInformation() {

        ExtractedCustomerIntent result
                = extractor.extract("My house is near the main market");

        assertEquals(CustomerIntent.PROVIDE_LANDMARK, result.intent());
    }

    @Test
    void extractsSlotWithoutReattemptRequest() {

        ExtractedCustomerIntent result
                = extractor.extract("Afternoon works for me");

        assertEquals(CustomerIntent.SELECT_DELIVERY_SLOT, result.intent());
        assertEquals("AFTERNOON", result.deliverySlot());
    }

    @Test
    void doesNotInterpretAmbiguousKalAsTomorrow() {

        ExtractedCustomerIntent result
                = extractor.extract("Kal");

        assertNull(result.deliveryDate());
    }


    }
