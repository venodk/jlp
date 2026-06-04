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

    String LABEL_TYPE_SHOW_WAS_THEN_NOW = "ShowWasThenNow";
    String LABEL_TYPE_SHOW_PERC_DISCOUNT = "ShowPercDscount";
    String CURRENCY_SYMBOL = "£";
    String WAS_LABEL_PREFIX = "Was ";
    String THEN_LABEL_PREFIX = ", then ";
    String NOW_LABEL_PREFIX = ", now ";
    String PERCENT_OFF_LABEL_SUFFIX = "% off - now ";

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
        BigDecimal priceValue = new BigDecimal(price.replace(CURRENCY_SYMBOL, ""));
        if (priceValue.compareTo(BigDecimal.TEN) >= 0 && priceValue.stripTrailingZeros().scale() <= 0) {
            return CURRENCY_SYMBOL + priceValue.toBigInteger().toString();
        }
        return CURRENCY_SYMBOL + priceValue.setScale(2, RoundingMode.HALF_UP).toString();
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

        if (LABEL_TYPE_SHOW_WAS_THEN_NOW.equals(labelType) && !thenPrice.isEmpty()) {
            return WAS_LABEL_PREFIX + formatDisplayPrice(wasPrice) + THEN_LABEL_PREFIX + formatDisplayPrice(thenPrice) + NOW_LABEL_PREFIX + formatDisplayPrice(nowPrice);
        } else if (LABEL_TYPE_SHOW_PERC_DISCOUNT.equals(labelType)) {
            BigDecimal was = new BigDecimal(wasPrice.replace(CURRENCY_SYMBOL, ""));
            BigDecimal now = new BigDecimal(nowPrice.replace(CURRENCY_SYMBOL, ""));
            BigDecimal discount = was.subtract(now).divide(was, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
            return discount.stripTrailingZeros().toPlainString() + PERCENT_OFF_LABEL_SUFFIX + formatDisplayPrice(nowPrice);
        } else {
            return WAS_LABEL_PREFIX + formatDisplayPrice(wasPrice) + NOW_LABEL_PREFIX + formatDisplayPrice(nowPrice);
        }
    }
}