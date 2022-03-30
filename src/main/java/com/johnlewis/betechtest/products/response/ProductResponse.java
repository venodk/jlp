package com.johnlewis.betechtest.products.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductResponse
{
    private List<ProductDto> productDtos;

    public List<ProductDto> getProducts() {
        return productDtos;
    }

    public void setProducts(List<ProductDto> productDtos) {
        this.productDtos = productDtos;
    }

    @Override
    public String toString() {
        return "ProductResponse{" +
                "products=" + productDtos +
                '}';
    }
}
