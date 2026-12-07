package com.johnlewis.betechtest.products.controller;

import com.johnlewis.betechtest.products.ProductsApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.util.stream.Stream;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = ProductsApplication.class)
@AutoConfigureMockMvc
public class ProductsControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${jl.api.url}")
    private String apiUrl;

    private MockRestServiceServer mockServer;

    @BeforeEach
    public void init() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    private void mockExternalApi(String jsonResponse) {
        mockServer.expect(requestTo(apiUrl))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));
    }

    private String createValidProductJson(String productId, String title, String currentPrice, String originalPrice, String currentPrice2) {
        return "    {" +
               "      \"productId\": \"" + productId + "\"," +
               "      \"title\": \"" + title + "\"," +
               "      \"variantPriceRange\": {" +
               "        \"display\": {" +
               "          \"max\": \"" + currentPrice + "\"" +
               "        }," +
               "        \"reductionHistory\": [" +
               "          {" +
               "            \"chronology\": 0," +
               "            \"display\": {" +
               "              \"max\": \"" + originalPrice + "\"" +
               "            }" +
               "          }," +
               "          {" +
               "            \"chronology\": 1," +
               "            \"display\": {" +
               "              \"max\": \"" + (currentPrice2 != null ? currentPrice2 : currentPrice) + "\"" +
               "            }" +
               "          }" +
               "        ]" +
               "      }" +
               "    }";
    }

    private String createProductResponseWithProducts(String... productJsonStrings) {
        return "{" +
               "  \"products\": [" +
               String.join(",", productJsonStrings) +
               "  ]" +
               "}";
    }

    private String createSingleProductResponse(String productId, String title, String currentPrice, String originalPrice, String currentPrice2) {
         return createProductResponseWithProducts(createValidProductJson(productId, title, currentPrice, originalPrice, currentPrice2));
    }

    private static Stream<Arguments> provideTestArguments() {
        return Stream.of(
                // labelType, expectedLabel, nowPrice, wasPrice, thenPrice, expectedFormattedNowPrice
                // Integer price formatting tests (>= 10)
                Arguments.of("ShowWasNow", "Was £12, now £6.00", "£6.00", "£12.00", "£8.00", "£6.00"),
                Arguments.of("ShowWasThenNow", "Was £12, then £8.00, now £6.00", "£6.00", "£12.00", "£8.00", "£6.00"),
                Arguments.of("ShowPercDscount", "50% off - now £6.00", "£6.00", "£12.00", "£8.00", "£6.00"),
                Arguments.of("UnknownLabel", "Was £12, now £6.00", "£6.00", "£12.00", "£8.00", "£6.00"),
                Arguments.of(null, "Was £12, now £6.00", "£6.00", "£12.00", "£8.00", "£6.00"),

                // Decimal price formatting tests (< 10 or with decimals)
                Arguments.of("ShowWasNow", "Was £25, now £9.50", "£9.50", "£25.03", null, "£9.50"),
                Arguments.of("ShowWasNow", "Was £25, now £19.50", "£19.50", "£25.00", null, "£19.50"),
                Arguments.of("ShowWasThenNow", "Was £25, then £15, now £9.50", "£9.50", "£25.00", "£15.01", "£9.50"),
                Arguments.of("ShowPercDscount", "62% off - now £9.50", "£9.50", "£25.00", null, "£9.50"),
                
                // Edge cases with formatting
                Arguments.of("ShowWasNow", "Was £20, now £15", "£15.00", "£20.00", null, "£15")
        );
    }

    @ParameterizedTest
    @MethodSource("provideTestArguments")
    public void whenGetDressesWithLabelType_thenReturnsFormattedLabel(
            String labelType, String expectedLabel, String nowPrice, String wasPrice, String thenPrice, String expectedFormattedNowPrice) throws Exception {
        
        String mockApiResponse = createSingleProductResponse("109944367", "John Lewis Kids' Floral Smock Jersey Dress", nowPrice, wasPrice, thenPrice);
        mockExternalApi(mockApiResponse);

        String url = "/products/dresses/reduced";
        if (labelType != null) {
            url += "?labelType=" + labelType;
        }

        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productId").value("109944367"))
                .andExpect(jsonPath("$[0].title").value("John Lewis Kids' Floral Smock Jersey Dress"))
                .andExpect(jsonPath("$[0].nowPrice").value(expectedFormattedNowPrice))
                .andExpect(jsonPath("$[0].priceLabel").value(expectedLabel));

        mockServer.verify();
        // Reset mock server to prevent verification issues in subsequent parametrized runs if we were doing more complex assertions
        mockServer.reset();
    }

    @Test
    public void whenApiReturnsProductWithInvalidPrice_thenItIsSkipped() throws Exception {
        String validProduct = createValidProductJson("1", "Valid Dress", "£6.00", "£12.00", null);
        String invalidProduct = "    {" +
                "      \"productId\": \"2\"," +
                "      \"title\": \"Invalid Dress\"," +
                "      \"variantPriceRange\": {" +
                "        \"display\": {" +
                "          \"max\": \"invalid_price\"" +
                "        }," +
                "        \"reductionHistory\": [" +
                "          {" +
                "            \"chronology\": 0," +
                "            \"display\": {" +
                "              \"max\": \"£12.00\"" +
                "            }" +
                "          }" +
                "        ]" +
                "      }" +
                "    }";
        String mockApiResponse = createProductResponseWithProducts(validProduct, invalidProduct);
        mockExternalApi(mockApiResponse);

        mockMvc.perform(get("/products/dresses/reduced"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productId").value("1"));

        mockServer.verify();
    }

    @Test
    public void whenApiReturnsProductWithNoReductionHistory_thenItIsSkipped() throws Exception {
        String noHistoryProduct = "    {" +
                "      \"productId\": \"1\"," +
                "      \"title\": \"No History Dress\"," +
                "      \"variantPriceRange\": {" +
                "        \"display\": {" +
                "          \"max\": \"£6.00\"" +
                "        }," +
                "        \"reductionHistory\": []" +
                "      }" +
                "    }";
        String mockApiResponse = createProductResponseWithProducts(noHistoryProduct);
        mockExternalApi(mockApiResponse);

        mockMvc.perform(get("/products/dresses/reduced"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        mockServer.verify();
    }
}