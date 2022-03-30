package com.johnlewis.betechtest.products.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ColorSwatchDto {

    private String basicColor;
    private String skuId;

    public String getBasicColor() {
        return basicColor;
    }

    public void setBasicColor(String color) {
        this.basicColor = color;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    @Override
    public String toString() {
        return "ColorSwatchDto{" +
                "basicColor='" + basicColor + '\'' +
                ", skuId='" + skuId + '\'' +
                '}';
    }
}
