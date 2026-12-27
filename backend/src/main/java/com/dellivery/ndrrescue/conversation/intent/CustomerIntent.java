package com.dellivery.ndrrescue.conversation.intent;

public enum CustomerIntent {

    // Safety and conversation termination
    OPT_OUT,
    ABUSIVE_OR_ANGRY,

    // Delivery refusal and order disputes
    REFUSE_DELIVERY,
    DENY_ORDER,

    // Delivery resolution
    REQUEST_REATTEMPT,
    CONFIRM_REATTEMPT,
    REQUEST_PREPAID,

    // Address correction
    PROVIDE_ADDRESS,
    PROVIDE_LANDMARK,
    PROVIDE_PINCODE,

    // Delivery preferences
    SELECT_DELIVERY_DATE,
    SELECT_DELIVERY_SLOT,

    // General conversation
    ASK_DELIVERY_STATUS,
    GREETING,
    OFF_TOPIC,
    UNKNOWN
}