package com.johnlewis.betechtest.products.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Objects;

/**
 * For a product that is not on sale it will just have a now value.
 * For a product that has been reduced once it will have a was and now value.
 * For a prodcut that has been reduced more than once it will have all values.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Price {

    private String was;
    private String then;
    private String now;

    public Price(String was, String then, String now) {
        this.was = was;
        this.now = now;
        this.then = then;
    }

    public String getWas() {
        return was;
    }

    public void setWas(String was) {
        this.was = was;
    }

    public String getNow() {
        return now;
    }

    public void setNow(String now) {
        this.now = now;
    }

    public String getThen() {
        return then;
    }

    public void setThen(String then) {
        this.then = then;
    }

    @Override
    public String toString() {
        return "Price{" +
                "was='" + was + '\'' +
                ", then='" + then + '\'' +
                ", now='" + now + '\'' +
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
        Price price = (Price) o;
        return Objects.equals(was, price.was) && Objects.equals(then, price.then) && Objects.equals(now, price.now);
    }

    @Override
    public int hashCode() {
        return Objects.hash(was, then, now);
    }
}
