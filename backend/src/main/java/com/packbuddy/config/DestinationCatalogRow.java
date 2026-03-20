package com.packbuddy.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Row shape for {@code data/destinations-catalog.json} (bundled real destinations matching frontend assets).
 * <p>
 * When {@code imageUrl} is null, the Angular app uses local files under {@code assets/images/destinations/}
 * (city slug, e.g. {@code shimla.jpg}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DestinationCatalogRow(
        String city,
        String country,
        String category,
        String description,
        double basePricePerPerson,
        String imageUrl,
        double latitude,
        double longitude) {}
