package com.johnlewis.betechtest.products.mapper;

import com.johnlewis.betechtest.products.response.ProductDto;
import com.johnlewis.betechtest.products.response.ReducedProduct;
import com.johnlewis.betechtest.products.response.ReductionHistoryDto;
import com.johnlewis.betechtest.products.response.VariantPriceRangeDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ReducedProductMapper {

    ReducedProductMapper INSTANCE = Mappers.getMapper(ReducedProductMapper.class);

    @Mapping(target = "productId", source = "productDto.productId")
    @Mapping(target = "title", source = "productDto.title")
    @Mapping(target = "nowPrice", source = "productDto.variantPriceRange.display.max", qualifiedByName = "formatPrice")
    @Mapping(target = "priceLabel", expression = "java(calculatePriceLabel(productDto.getVariantPriceRange(), labelType))")
    ReducedProduct toReducedProduct(ProductDto productDto, @Context String labelType);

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

    default String calculatePriceLabel(VariantPriceRangeDto variantPriceRange, String labelType) {
        if (variantPriceRange == null || variantPriceRange.getReductionHistory() == null || variantPriceRange.getReductionHistory().isEmpty()) {
            return "";
        }
        
        List<ReductionHistoryDto> history = variantPriceRange.getReductionHistory().stream()
                .sorted(Comparator.comparingInt(ReductionHistoryDto::getChronology))
                .collect(Collectors.toList());

        String wasPrice = history.get(0).getDisplay().getMax();
        String thenPrice = history.size() > 1 ? history.get(1).getDisplay().getMax() : "";
        String nowPrice = variantPriceRange.getDisplay().getMax();

        if ("ShowWasThenNow".equals(labelType) && !thenPrice.isEmpty()) {
            return "Was " + formatDisplayPrice(wasPrice) + ", then " + formatDisplayPrice(thenPrice) + ", now " + formatDisplayPrice(nowPrice);
        } else if ("ShowPercDscount".equals(labelType)) {
            BigDecimal was = new BigDecimal(wasPrice.replace("£", ""));
            BigDecimal now = new BigDecimal(nowPrice.replace("£", ""));
            BigDecimal discount = was.subtract(now).divide(was, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
            return discount.stripTrailingZeros().toPlainString() + "% off - now " + formatDisplayPrice(nowPrice);
        } else {
            return "Was " + formatDisplayPrice(wasPrice) + ", now " + formatDisplayPrice(nowPrice);
        }
    }
}