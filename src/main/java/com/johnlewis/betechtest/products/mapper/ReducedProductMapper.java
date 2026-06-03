package com.johnlewis.betechtest.products.mapper;

import com.johnlewis.betechtest.products.response.ProductDto;
import com.johnlewis.betechtest.products.response.ReducedProduct;
import com.johnlewis.betechtest.products.response.ReductionHistoryDto;
import com.johnlewis.betechtest.products.response.VariantPriceRangeDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;

@Mapper(componentModel = "spring")
public interface ReducedProductMapper {

    ReducedProductMapper INSTANCE = Mappers.getMapper(ReducedProductMapper.class);

    @Mapping(target = "productId", source = "productId")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "nowPrice", source = "variantPriceRange.display.max", qualifiedByName = "formatPrice")
    @Mapping(target = "priceLabel", source = "variantPriceRange", qualifiedByName = "calculatePriceLabel")
    ReducedProduct toReducedProduct(ProductDto productDto);

    @Named("formatPrice")
    default String formatDisplayPrice(String price) {
        if (price == null || price.isEmpty()) {
            return price;
        }
        BigDecimal priceValue = new BigDecimal(price.replace("£", ""));
        if (priceValue.compareTo(BigDecimal.TEN) >= 0 && priceValue.stripTrailingZeros().scale() <= 0) {
            return "£" + priceValue.toBigInteger().toString();
        }
        return "£" + priceValue.setScale(2, RoundingMode.HALF_UP).toString();
    }

    @Named("calculatePriceLabel")
    default String calculatePriceLabel(VariantPriceRangeDto variantPriceRange) {
        String wasPrice = variantPriceRange.getReductionHistory().stream()
                .min(Comparator.comparingInt(ReductionHistoryDto::getChronology))
                .map(h -> h.getDisplay().getMax())
                .orElse("");
        String nowPrice = variantPriceRange.getDisplay().getMax();
        return "Was " + formatDisplayPrice(wasPrice) + ", now " + formatDisplayPrice(nowPrice);
    }
}