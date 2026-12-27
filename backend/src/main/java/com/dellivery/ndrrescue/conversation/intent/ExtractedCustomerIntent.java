
package com.dellivery.ndrrescue.conversation.intent;

import java.time.LocalDate;

import com.dellivery.ndrrescue.conversation.language.CustomerLanguage;

public record ExtractedCustomerIntent(
        CustomerIntent intent,
        CustomerLanguage language,
        String pincode,
        String deliverySlot,
        LocalDate deliveryDate,
        boolean explicitConfirmation
) {
}
