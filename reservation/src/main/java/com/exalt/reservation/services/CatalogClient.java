package com.exalt.reservation.services;

import com.exalt.reservation.dto.ItemAvailabilityDTO;
import com.exalt.reservation.exceptions.notfound.ItemNotFoundException;
import com.exalt.reservation.exceptions.unavailable.CatalogUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

/**
 * a synchronous HTTP client for querying/updating item and copy availability
 * on the Catalog service - this service does not own that data
 * @author Mohammad Rimawi
 */
@Component
public class CatalogClient {
    private final RestClient catalogRestClient;
    private final ObjectMapper objectMapper;

    @Value("${reservation.internal-service-key}")
    private String internalServiceKey;

    /**
     * constructor injection
     * @param catalogRestClient
     * @param objectMapper
     */
    public CatalogClient(RestClient catalogRestClient, ObjectMapper objectMapper) {
        this.catalogRestClient = catalogRestClient;
        this.objectMapper = objectMapper;
    }

    /**
     * fetches availability info for an item/copy pair.
     * Catalog wraps every response in its ApiResponse envelope ({status, timestamp, data}),
     * so the raw response is deserialized generically first and the actual DTO is
     * extracted from the "data" field
     * @param itemId
     * @param copyId null for online items
     * @return
     * @throws ItemNotFoundException if the item or copy doesn't exist
     */
    @CircuitBreaker(name = "catalogService", fallbackMethod = "getAvailabilityFallback")
    @Retry(name = "catalogService")
    public ItemAvailabilityDTO getAvailability(String itemId, String copyId) {
        try {
            String uri = copyId != null
                    ? "/api/library-items/{itemId}/availability?copyId={copyId}"
                    : "/api/library-items/{itemId}/availability";

            var request = copyId != null
                    ? catalogRestClient.get().uri(uri, itemId, copyId)
                    : catalogRestClient.get().uri(uri, itemId);

            Map<String, Object> response = request
                    .header("X-Internal-Service-Key", internalServiceKey)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            Object data = response.get("data");
            return objectMapper.convertValue(data, ItemAvailabilityDTO.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                throw new ItemNotFoundException("Item or copy not found in catalog");
            }
            throw e;
        }
    }

    /**
     * tells the Catalog service to mark a specific copy's availability - internal, service-to-service only
     * @param itemId
     * @param copyId
     * @param available
     */
    @CircuitBreaker(name = "catalogService", fallbackMethod = "setCopyAvailabilityFallback")
    @Retry(name = "catalogService")
    public void setCopyAvailability(String itemId, String copyId, boolean available) {
        catalogRestClient.patch()
                .uri("/api/library-items/{itemId}/copies/{copyId}/availability", itemId, copyId)
                .header("X-Internal-Service-Key", internalServiceKey)
                .body(new SetAvailabilityRequest(available))
                .retrieve()
                .toBodilessEntity();
    }

    private record SetAvailabilityRequest(boolean available) {}

    private ItemAvailabilityDTO getAvailabilityFallback(String itemId, String copyId, Throwable t) {
        throw new CatalogUnavailableException("Catalog service is currently unavailable");
    }

    private void setCopyAvailabilityFallback(String itemId, String copyId, boolean available, Throwable t) {
        throw new CatalogUnavailableException("Catalog service is currently unavailable");
    }
}