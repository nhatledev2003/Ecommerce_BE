package com.example.ecommerce_be.model;

public class MomoCheckStatusRequest {
    private String partnerCode;



    private String orderId;

    private String lang;

    private String requestId;

    private String signature;


    public String getPartnerCode() { return partnerCode; }
    public void setPartnerCode(String partnerCode) { this.partnerCode = partnerCode; }




    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }



    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }



    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }



    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
}
