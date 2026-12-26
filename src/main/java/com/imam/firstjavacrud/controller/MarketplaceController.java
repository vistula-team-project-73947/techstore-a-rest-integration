package com.imam.firstjavacrud.controller;

import com.imam.firstjavacrud.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class MarketplaceController {

    private final ProductRepository repository;
    private final RestClient partnerClient;

    public MarketplaceController(
            ProductRepository repository,
            @Value("${partner.api.base-url:http://localhost:8081}")
            String partnerUrl) {

        this.repository = repository;

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        this.partnerClient = RestClient.builder()
                .baseUrl(partnerUrl)
                .requestFactory(factory)
                .build();
    }

    @GetMapping("/marketplace")
    public String marketplace(Model model) {

        model.addAttribute("localProducts", repository.findAll());

        try {
            List<ExternalProduct> externalProducts =
                    partnerClient.get()
                            .uri("/api/products")
                            .retrieve()
                            .body(new ParameterizedTypeReference<
                                    List<ExternalProduct>>() {});

            model.addAttribute("externalProducts",
                    externalProducts == null ? List.of() : externalProducts);
            model.addAttribute("externalAvailable", true);

        } catch (RestClientException e) {
            model.addAttribute("externalProducts", List.of());
            model.addAttribute("externalAvailable", false);
        }

        return "marketplace";
    }

    public record ExternalProduct(
            Long id,
            String name,
            String category,
            BigDecimal price,
            Integer stock
    ) {}
}