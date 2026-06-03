package com.johnlewis.betechtest.products.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReducedProduct {
    private final String productId;
    private final String title;
    private final String nowPrice;
    private final String priceLabel;
}