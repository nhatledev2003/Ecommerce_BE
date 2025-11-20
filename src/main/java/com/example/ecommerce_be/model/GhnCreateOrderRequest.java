package com.example.ecommerce_be.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

@Data
public class GhnCreateOrderRequest {
    @JsonProperty("payment_type_id")
    private Integer paymentTypeId = 2;
    private String note = "BakiStore";
    @JsonProperty("required_note")
    private String requiredNote="KHONGCHOXEMHANG";
    @JsonProperty("from_name")
    private String fromName="BakiStore";
    @JsonProperty("from_phone")
    private String fromPhone="0394628169";
    @JsonProperty("from_address")
    private String fromAddress="72 Thành Thái, Phường 14, Quận 10, Hồ Chí Minh, Vietnam";
    @JsonProperty("from_ward_name")
    private String fromWardName="Phường 14";
    @JsonProperty("from_district_name")
    private String fromDistrictName="Quận 10";
    @JsonProperty("from_province_name")
    private String fromProvinceName ="HCM";
    @JsonProperty("return_phone")
    private String returnPhone="0394628169";
    @JsonProperty("return_address")
    private String returnAddress="72 Thành Thái, Phường 14, Quận 10, Hồ Chí Minh, Vietnam";
    @JsonProperty("return_district_id")
    private Integer returnDistrictId = null;
    @JsonProperty("return_ward_code")
    private String returnWardCode="";
    @JsonProperty("client_order_code")
    private String clientOrderCode="";
    @JsonProperty("to_name")
    private String toName;
    @JsonProperty("to_phone")
    private String toPhone;
    @JsonProperty("to_address")
    private String toAddress;
    @JsonProperty("to_ward_code")
    private String toWardCode="20308" ;
    @JsonProperty("to_district_id")
    private Integer toDistrictId=1444;
    @JsonProperty("cod_amount")
    private Integer codAmount;
    private String content="";
    private Integer weight=1;
    private Integer length=1;
    private Integer width=1;
    private Integer height=10;
    @JsonProperty("pick_station_id")
    private Integer pickStationId=1444;
    @JsonProperty("deliver_station_id")
    private Integer deliverStationId=null;
    @JsonProperty("insurance_value")
    private Integer insuranceValue;
    @JsonProperty("service_id")
    private Integer serviceId=0;
    @JsonProperty("service_type_id")
    private Integer serviceTypeId=2;
    private String coupon;
    @JsonProperty("pick_shift")
    private List<Integer> pickShift = Arrays.asList(2 );
    private List<GhnItem> items;
}

