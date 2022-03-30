package com.johnlewis.betechtest.products.response;

import java.util.List;
import java.util.Objects;

public class Product {

    private String productId;
    private String title;
    private Price price;
    private List<ColorSwatch> colorSwatches;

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

    public Price getPrice() {
        return price;
    }

    public void setPrice(Price price) {
        this.price = price;
    }

    public List<ColorSwatch> getColorSwatches() {
        return colorSwatches;
    }

    public void setColorSwatches(List<ColorSwatch> colorSwatches) {
        this.colorSwatches = colorSwatches;
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId='" + productId + '\'' +
                ", title='" + title + '\'' +
                ", price=" + price +
                ", colorSwatches=" + colorSwatches +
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
        Product product = (Product) o;
        return Objects.equals(productId, product.productId) && Objects.equals(title, product.title) && Objects.equals(price, product.price) && Objects.equals(colorSwatches, product.colorSwatches);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, title, price, colorSwatches);
    }
}
