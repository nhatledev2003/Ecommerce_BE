package com.example.ecommerce_be.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class GhnOrderDetailResponse {
    private Integer code;
    private String message;
    private GhnOrderDetailData data;
}

@Data
class GhnOrderDetailData {
    @JsonProperty("shop_id")
    private Long shopId;
    @JsonProperty("client_id")
    private Long clientId;
    @JsonProperty("order_code")
    private String orderCode;
    private String status;
    // Other fields omitted for brevity
}

