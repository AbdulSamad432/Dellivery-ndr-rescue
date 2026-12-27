
package com.dellivery.ndrrescue.conversation.entity;

public enum ConversationStatus {

    INITIATED,
    AWAITING_CUSTOMER,
    COLLECTING_INFORMATION,
    AWAITING_CONFIRMATION,
    PROCESSING_ACTION,
    RESOLVED,
    ESCALATED,
    CLOSED_REFUSED,
    CLOSED_ABUSIVE,
    OPTED_OUT,
    EXPIRED
}
