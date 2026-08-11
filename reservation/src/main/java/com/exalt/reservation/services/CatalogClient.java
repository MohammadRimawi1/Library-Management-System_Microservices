package com.exalt.reservation.services;

import com.exalt.reservation.dto.ItemAvailabilityDTO;
import com.exalt.reservation.exceptions.ItemNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * a synchronous HTTP client for querying/updating item and copy availability
 * on the Catalog service - this service does not own that data
 * @author Mohammad Rimawi
 */
@Component
public class CatalogClient {
    private final RestClient catalogRestClient;

    @Value("${reservation.internal-service-key}")
    private String internalServiceKey;

    /**
     * constructor injection
     * @param catalogRestClient
     */
    public CatalogClient(RestClient catalogRestClient) {
        this.catalogRestClient = catalogRestClient;
    }

    /**
     * fetches availability info for an item/copy pair
     * @param itemId
     * @param copyId null for online items
     * @return
     * @throws ItemNotFoundException if the item or copy doesn't exist
     */
    public ItemAvailabilityDTO getAvailability(String itemId, String copyId) {
        try {
            String uri = copyId != null
                    ? "/api/library-items/{itemId}/availability?copyId={copyId}"
                    : "/api/library-items/{itemId}/availability";

            return copyId != null
                    ? catalogRestClient.get().uri(uri, itemId, copyId).retrieve().body(ItemAvailabilityDTO.class)
                    : catalogRestClient.get().uri(uri, itemId).retrieve().body(ItemAvailabilityDTO.class);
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
    public void setCopyAvailability(String itemId, String copyId, boolean available) {
        catalogRestClient.patch()
                .uri("/api/library-items/{itemId}/copies/{copyId}/availability", itemId, copyId)
                .header("X-Internal-Service-Key", internalServiceKey)
                .body(new SetAvailabilityRequest(available))
                .retrieve()
                .toBodilessEntity();
    }

    private record SetAvailabilityRequest(boolean available) {}
}