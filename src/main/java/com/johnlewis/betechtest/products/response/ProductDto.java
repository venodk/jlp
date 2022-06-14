package com.johnlewis.betechtest.products.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductDto {
    private final String productId;
    private final String title;
    private final VariantPriceRangeDto variantPriceRange;
    private final List<ColorSwatchDto> colorSwatches;
}
