
package com.dellivery.ndrrescue.conversation.entity;

public class ConversationContextData {

    private String currentIntent;

    private String pendingInformation;

    private String proposedAction;

    private String addressLine1;

    private String landmark;

    private String pincode;

    private String deliveryDate;

    private String deliverySlot;

    private Boolean confirmationReceived = false;

    public ConversationContextData() {
    }

    public String getCurrentIntent() {
        return currentIntent;
    }

    public void setCurrentIntent(String currentIntent) {
        this.currentIntent = currentIntent;
    }

    public String getPendingInformation() {
        return pendingInformation;
    }

    public void setPendingInformation(String pendingInformation) {
        this.pendingInformation = pendingInformation;
    }

    public String getProposedAction() {
        return proposedAction;
    }

    public void setProposedAction(String proposedAction) {
        this.proposedAction = proposedAction;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(String deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getDeliverySlot() {
        return deliverySlot;
    }

    public void setDeliverySlot(String deliverySlot) {
        this.deliverySlot = deliverySlot;
    }

    public Boolean getConfirmationReceived() {
        return confirmationReceived;
    }

    public void setConfirmationReceived(Boolean confirmationReceived) {
        this.confirmationReceived = confirmationReceived;
    }
}
