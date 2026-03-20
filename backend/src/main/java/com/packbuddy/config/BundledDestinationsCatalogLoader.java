package com.packbuddy.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packbuddy.entities.Destination;
import com.packbuddy.repositories.DestinationRepository;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Syncs the destinations table with {@code data/destinations-catalog.json}.
 * <p>
 * This is idempotent: existing destinations (by city+country) are updated, and missing ones are inserted.
 * Set {@code app.load-bundled-destinations-if-empty=false} to rely only on data you insert in Oracle.
 */
@Component
@Order(100)
@ConditionalOnProperty(name = "app.load-bundled-destinations-if-empty", havingValue = "true", matchIfMissing = true)
public class BundledDestinationsCatalogLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BundledDestinationsCatalogLoader.class);
    private static final String CATALOG_RESOURCE = "data/destinations-catalog.json";

    private final DestinationRepository destinationRepository;
    private final ObjectMapper objectMapper;

    public BundledDestinationsCatalogLoader(DestinationRepository destinationRepository, ObjectMapper objectMapper) {
        this.destinationRepository = destinationRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        ClassPathResource resource = new ClassPathResource(CATALOG_RESOURCE);
        if (!resource.exists()) {
            log.warn("Bundled catalog missing at classpath:{} — skipping load.", CATALOG_RESOURCE);
            return;
        }

        try (InputStream in = resource.getInputStream()) {
            List<DestinationCatalogRow> rows =
                    objectMapper.readValue(in, new TypeReference<>() {});

            // Existing rows may already contain a partial dataset; we upsert from the bundled catalog.
            List<Destination> existing = destinationRepository.findAll();
            Map<String, Destination> existingByKey = existing.stream()
                    .collect(Collectors.toMap(this::keyOf, Function.identity(), (a, b) -> a));

            List<Destination> toSave = new ArrayList<>();
            for (DestinationCatalogRow r : rows) {
                String key = keyOf(r);
                Destination dest = existingByKey.get(key);
                if (dest != null) {
                    dest.setCategory(r.category());
                    dest.setDescription(r.description());
                    dest.setBasePricePerPerson(r.basePricePerPerson());
                    dest.setImageUrl(r.imageUrl());
                    dest.setLatitude(r.latitude());
                    dest.setLongitude(r.longitude());
                    toSave.add(dest);
                } else {
                    toSave.add(toEntity(r));
                }
            }

            if (!toSave.isEmpty()) {
                destinationRepository.saveAll(toSave);
            }

            log.info(
                    "Synced destinations with bundled catalog {}: upserted {}, existing {}, catalog {}.",
                    CATALOG_RESOURCE,
                    toSave.size(),
                    existing.size(),
                    rows.size());
        }
    }

    private String keyOf(DestinationCatalogRow r) {
        return key(r.city(), r.country());
    }

    private String keyOf(Destination d) {
        return key(d.getCity(), d.getCountry());
    }

    private String key(String city, String country) {
        String c = city == null ? "" : city.trim().toLowerCase();
        String cnt = country == null ? "" : country.trim().toLowerCase();
        return c + "|" + cnt;
    }

    private Destination toEntity(DestinationCatalogRow r) {
        Destination d = new Destination();
        d.setCity(r.city());
        d.setCountry(r.country());
        d.setCategory(r.category());
        d.setDescription(r.description());
        d.setBasePricePerPerson(r.basePricePerPerson());
        d.setImageUrl(r.imageUrl());
        d.setLatitude(r.latitude());
        d.setLongitude(r.longitude());
        return d;
    }
}
