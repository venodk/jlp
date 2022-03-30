package com.johnlewis.betechtest.products.response;

import java.util.Objects;

public class ColorSwatch {

    private String color;
    private String skuId;

    public ColorSwatch(String color, String skuId) {
        this.color = color;
        this.skuId = skuId;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    @Override
    public String toString() {
        return "ColorSwatch{" +
                "color='" + color + '\'' +
                ", skuId='" + skuId + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ColorSwatch that = (ColorSwatch) o;
        return Objects.equals(color, that.color) && Objects.equals(skuId, that.skuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, skuId);
    }
}
