package com.johnlewis.betechtest.products.controller;

import com.johnlewis.betechtest.products.ProductsApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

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

    private String createSingleProductResponse(String productId, String title, String currentPrice, String originalPrice, String currentPrice2) {
         return "{" +
                "  \"products\": [" +
                "    {" +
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
                "    }" +
                "  ]" +
                "}";
    }

    @ParameterizedTest
    @CsvSource({
            "ShowWasNow, 'Was £12, now £6.00'",
            "ShowWasThenNow, 'Was £12, then £8.00, now £6.00'",
            "ShowPercDscount, '50% off - now £6.00'",
            "UnknownLabel, 'Was £12, now £6.00'", // Fallback to ShowWasNow
            ", 'Was £12, now £6.00'" // No label provided, fallback to ShowWasNow
    })
    public void whenGetDressesWithLabelType_thenReturnsFormattedLabel(String labelType, String expectedLabel) throws Exception {
        String mockApiResponse = createSingleProductResponse("109944367", "John Lewis Kids' Floral Smock Jersey Dress", "£6.00", "£12.00", "£8.00");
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
                .andExpect(jsonPath("$[0].nowPrice").value("£6.00"))
                .andExpect(jsonPath("$[0].priceLabel").value(expectedLabel));

        mockServer.verify();
    }
}