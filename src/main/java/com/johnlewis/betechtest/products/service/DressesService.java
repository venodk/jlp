package com.johnlewis.betechtest.products.service;

import com.johnlewis.betechtest.products.mapper.ProductMapper;
import com.johnlewis.betechtest.products.mapper.ReducedProductMapper;
import com.johnlewis.betechtest.products.response.Product;
import com.johnlewis.betechtest.products.response.ProductDto;
import com.johnlewis.betechtest.products.response.ProductResponse;
import com.johnlewis.betechtest.products.response.ReducedProduct;
import com.johnlewis.betechtest.products.response.ReductionHistoryDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class DressesService {
    private final String johnLewisDressApi;
    private final RestTemplate restTemplate;
    private final ProductMapper productMapper;
    private final ReducedProductMapper reducedProductMapper;

    @Autowired
    DressesService(RestTemplate restTemplate, ProductMapper productMapper, ReducedProductMapper reducedProductMapper, @Value("${jl.api.url}") String apiUrl) {
        this.restTemplate = restTemplate;
        this.productMapper = productMapper;
        this.reducedProductMapper = reducedProductMapper;
        this.johnLewisDressApi = apiUrl;
    }

    public List<Product> getDresses() {
        ProductResponse productResponse = getProductsFromApi();
        final List<Product> products = new ArrayList<>();
        if (productResponse != null && productResponse.getProducts() != null) {
            final List<Product> mappedProducts = productResponse.getProducts().stream()
                .map(this::errorHandledProductMapping)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
            products.addAll(mappedProducts);
        }
        return products;
    }

    public List<ReducedProduct> getReducedPriceDresses(String labelType) {
        ProductResponse productResponse = getProductsFromApi();
        if (productResponse == null || productResponse.getProducts() == null) {
            return new ArrayList<>();
        }
        return productResponse.getProducts().stream()
                .filter(this::isReduced)
                .map(productDto -> reducedProductMapper.toReducedProduct(productDto, labelType))
                .collect(Collectors.toList());
    }

    private boolean isReduced(ProductDto productDto) {
        if (productDto.getVariantPriceRange() == null || productDto.getVariantPriceRange().getReductionHistory() == null || productDto.getVariantPriceRange().getReductionHistory().isEmpty()) {
            return false;
        }
        String wasPriceStr = productDto.getVariantPriceRange().getReductionHistory().stream()
                .min(Comparator.comparingInt(ReductionHistoryDto::getChronology))
                .map(h -> h.getDisplay().getMax())
                .orElse(null);
        String nowPriceStr = productDto.getVariantPriceRange().getDisplay().getMax();

        if (wasPriceStr == null || nowPriceStr == null) {
            return false;
        }

        try {
            BigDecimal wasPrice = new BigDecimal(wasPriceStr.replace("£", ""));
            BigDecimal nowPrice = new BigDecimal(nowPriceStr.replace("£", ""));
            return nowPrice.compareTo(wasPrice) < 0;
        } catch (NumberFormatException e) {
            // As per README, if data is invalid, skip the record.
            // Returning false here will filter out this product from the stream.
            System.out.println("Could not parse price for product " + productDto.getProductId() + ". Skipping.");
            return false;
        }
    }

    private ProductResponse getProductsFromApi() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
            headers.set("User-Agent", "Back-end tech test");
            HttpEntity<String> entity = new HttpEntity<>(headers);
            return restTemplate.exchange(
                    johnLewisDressApi,
                    HttpMethod.GET,
                    entity,
                    ProductResponse.class)
                .getBody();
        } catch (RestClientException e) {
            System.out.println(e);
            return null;
        }
    }

    private Product errorHandledProductMapping(final ProductDto productDto) {
        try {
            return productMapper.toProduct(productDto);
        } catch (final Exception e) {
            System.out.println(e);
            return null;
        }
    }
}