package com.johnlewis.betechtest.products.mapper;

import com.johnlewis.betechtest.products.response.Display;
import com.johnlewis.betechtest.products.response.ProductDto;
import com.johnlewis.betechtest.products.response.ReducedProduct;
import com.johnlewis.betechtest.products.response.ReductionHistoryDto;
import com.johnlewis.betechtest.products.response.VariantPriceRangeDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ReducedProductMapperTest {

    private final ReducedProductMapper mapper = new ReducedProductMapperImpl();

    @ParameterizedTest
    @CsvSource({
            "9.99, '£9.99'",
            "10.00, '£10'",
            "10, '£10'",
            "10.50, '£10.50'",
            "200.00, '£200'"
    })
    void testFormatDisplayPrice(String input, String expected) {
        assertThat(mapper.formatDisplayPrice("£" + input)).isEqualTo(expected);
    }

    @Test
    void testToReducedProduct() {
        ProductDto dto = new ProductDto("123", "Test Dress",
                new VariantPriceRangeDto(new Display("£10.00"),
                        List.of(new ReductionHistoryDto(0, new Display("£20.00")))));

        ReducedProduct result = mapper.toReducedProduct(dto, "ShowWasNow");

        assertThat(result.getProductId()).isEqualTo("123");
        assertThat(result.getTitle()).isEqualTo("Test Dress");
        assertThat(result.getNowPrice()).isEqualTo("£10");
        assertThat(result.getPriceLabel()).isEqualTo("Was £20, now £10");
    }

    @Test
    void testCalculatePriceLabel_ShowWasNow() {
        VariantPriceRangeDto range = new VariantPriceRangeDto(new Display("£10.00"),
                List.of(new ReductionHistoryDto(0, new Display("£20.00"))));
        String label = mapper.calculatePriceLabel(range, "ShowWasNow");
        assertThat(label).isEqualTo("Was £20, now £10");
    }

    @Test
    void testCalculatePriceLabel_ShowWasThenNow() {
        VariantPriceRangeDto range = new VariantPriceRangeDto(new Display("£10.00"),
                List.of(
                        new ReductionHistoryDto(0, new Display("£20.00")),
                        new ReductionHistoryDto(1, new Display("£15.00"))
                ));
        String label = mapper.calculatePriceLabel(range, "ShowWasThenNow");
        assertThat(label).isEqualTo("Was £20, then £15, now £10");
    }

    @Test
    void testCalculatePriceLabel_ShowPercDscount() {
        VariantPriceRangeDto range = new VariantPriceRangeDto(new Display("£10.00"),
                List.of(new ReductionHistoryDto(0, new Display("£20.00"))));
        String label = mapper.calculatePriceLabel(range, "ShowPercDscount");
        assertThat(label).isEqualTo("50% off - now £10");
    }

    @Test
    void testCalculatePriceLabel_Fallback() {
        VariantPriceRangeDto range = new VariantPriceRangeDto(new Display("£10.00"),
                List.of(new ReductionHistoryDto(0, new Display("£20.00"))));
        String label = mapper.calculatePriceLabel(range, "SomeOtherLabel");
        assertThat(label).isEqualTo("Was £20, now £10");
    }

    @Test
    void testCalculatePriceLabel_NoThenPrice() {
        VariantPriceRangeDto range = new VariantPriceRangeDto(new Display("£10.00"),
                List.of(new ReductionHistoryDto(0, new Display("£20.00"))));
        String label = mapper.calculatePriceLabel(range, "ShowWasThenNow");
        assertThat(label).isEqualTo("Was £20, now £10");
    }

    @Test
    void testCalculatePriceLabel_EmptyHistory() {
        VariantPriceRangeDto range = new VariantPriceRangeDto(new Display("£10.00"), Collections.emptyList());
        String label = mapper.calculatePriceLabel(range, "ShowWasNow");
        assertThat(label).isEqualTo("");
    }
}