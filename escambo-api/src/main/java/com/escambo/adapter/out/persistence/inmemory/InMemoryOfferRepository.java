package com.escambo.adapter.out.persistence.inmemory;

import com.escambo.application.port.out.OfferRepository;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

@Component
@Profile("inmemory")
public class InMemoryOfferRepository implements OfferRepository {

    private final Map<String, Offer> store = new ConcurrentHashMap<>();

    @Override
    public Optional<Offer> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Offer save(Offer offer) {
        store.put(offer.id(), offer);
        return offer;
    }

    @Override
    public PageResult<Offer> searchActive(OfferFilter filter, PageQuery pageQuery) {
        var matches = store.values().stream()
                .filter(Offer::active)
                .filter(matchesIgnoringCase(filter.categoryCode(), Offer::categoryCode))
                .filter(matchesIgnoringCase(filter.neighborhood(), Offer::neighborhood))
                .filter(offer -> containsText(offer, filter.text()))
                .sorted(Comparator.comparing(Offer::createdAt).reversed())
                .toList();
        return InMemoryPages.page(matches, pageQuery);
    }

    @Override
    public List<Offer> findByOwner(String ownerId) {
        return store.values().stream()
                .filter(offer -> offer.ownerId().equals(ownerId))
                .sorted(Comparator.comparing(Offer::createdAt).reversed())
                .toList();
    }

    private static Predicate<Offer> matchesIgnoringCase(String expected, Function<Offer, String> field) {
        return offer -> Optional.ofNullable(expected).filter(value -> !value.isBlank())
                .map(value -> value.equalsIgnoreCase(field.apply(offer)))
                .orElse(true);
    }

    private static boolean containsText(Offer offer, String text) {
        return Optional.ofNullable(text).filter(value -> !value.isBlank())
                .map(value -> value.toLowerCase(Locale.ROOT))
                .map(value -> (offer.title() + " " + offer.description()).toLowerCase(Locale.ROOT).contains(value))
                .orElse(true);
    }
}
