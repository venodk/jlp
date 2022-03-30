package com.johnlewis.betechtest.products.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductDto {

    private String productId;
    private String title;
    private VariantPriceRangeDto variantPriceRange;
    private List<ColorSwatchDto> colorSwatches;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<ColorSwatchDto> getColorSwatches() {
        return colorSwatches;
    }

    public void setColorSwatches(List<ColorSwatchDto> colorSwatches) {
        this.colorSwatches = colorSwatches;
    }

    public VariantPriceRangeDto getVariantPriceRange() {
        return variantPriceRange;
    }

    public void setVariantPriceRange(VariantPriceRangeDto variantPriceRange) {
        this.variantPriceRange = variantPriceRange;
    }

    @Override
    public String toString() {
        return "ProductDto{" +
                "productId='" + productId + '\'' +
                ", title='" + title + '\'' +
                ", variantPriceRange=" + variantPriceRange +
                ", colorSwatches=" + colorSwatches +
                '}';
    }
}
