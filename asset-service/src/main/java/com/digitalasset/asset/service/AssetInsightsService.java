package com.digitalasset.asset.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.digitalasset.asset.client.UserDirectoryClient;
import com.digitalasset.asset.client.UserDirectoryClient.OwnerStatus;
import com.digitalasset.asset.dto.AssetSearchCriteria;
import com.digitalasset.asset.dto.AssetStatsResponse;
import com.digitalasset.asset.dto.OwnerPortfolioResponse;
import com.digitalasset.asset.entity.Asset;
import com.digitalasset.asset.repository.AssetRepository;

/**
 * New feature: asset search and filtering, dashboard statistics and owner portfolio
 * with owner verification through User Service.
 */
@Service
@Transactional(readOnly = true)
public class AssetInsightsService {

    private static final Set<String> SORT_FIELDS = Set.of("id", "name", "price", "assetType", "status", "owner");

    private final AssetRepository repository;
    private final UserDirectoryClient userDirectory;

    public AssetInsightsService(AssetRepository repository, UserDirectoryClient userDirectory) {
        this.repository = repository;
        this.userDirectory = userDirectory;
    }

    public List<Asset> search(AssetSearchCriteria criteria) {
        validate(criteria);

        Specification<Asset> spec = (root, query, cb) -> cb.conjunction();

        if (hasText(criteria.keyword())) {
            String like = "%" + criteria.keyword().trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.<String>get("name")), like),
                    cb.like(cb.lower(root.<String>get("description")), like)));
        }
        if (hasText(criteria.assetType())) {
            String type = criteria.assetType().trim().toLowerCase(Locale.ROOT);
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.<String>get("assetType")), type));
        }
        if (hasText(criteria.status())) {
            String status = criteria.status().trim().toLowerCase(Locale.ROOT);
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.<String>get("status")), status));
        }
        if (hasText(criteria.owner())) {
            String owner = criteria.owner().trim().toLowerCase(Locale.ROOT);
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.<String>get("owner")), owner));
        }
        if (criteria.minPrice() != null) {
            Double min = criteria.minPrice();
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.<Double>get("price"), min));
        }
        if (criteria.maxPrice() != null) {
            Double max = criteria.maxPrice();
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.<Double>get("price"), max));
        }

        return repository.findAll(spec, buildSort(criteria));
    }

    public AssetStatsResponse stats() {
        List<Asset> all = repository.findAll();

        double totalValue = all.stream().mapToDouble(AssetInsightsService::priceOf).sum();
        double average = all.isEmpty() ? 0.0 : totalValue / all.size();

        Map<String, Long> byStatus = all.stream().collect(Collectors.groupingBy(
                a -> label(a.getStatus()), TreeMap::new, Collectors.counting()));
        Map<String, Long> byType = all.stream().collect(Collectors.groupingBy(
                a -> label(a.getAssetType()), TreeMap::new, Collectors.counting()));
        Map<String, Double> byOwner = all.stream().collect(Collectors.groupingBy(
                a -> label(a.getOwner()), TreeMap::new, Collectors.summingDouble(AssetInsightsService::priceOf)));

        Asset top = all.stream()
                .max((a, b) -> Double.compare(priceOf(a), priceOf(b)))
                .orElse(null);

        return new AssetStatsResponse(all.size(), round(totalValue), round(average), byStatus, byType, byOwner, top);
    }

    public OwnerPortfolioResponse ownerPortfolio(String username, String authorizationHeader) {
        if (!hasText(username)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner username is required");
        }
        String owner = username.trim();
        List<Asset> assets = repository.findByOwnerIgnoreCase(owner);
        OwnerStatus status = userDirectory.lookupOwner(owner, authorizationHeader);
        double total = assets.stream().mapToDouble(AssetInsightsService::priceOf).sum();
        return new OwnerPortfolioResponse(owner, status, assets.size(), round(total), assets);
    }

    private void validate(AssetSearchCriteria c) {
        if ((c.minPrice() != null && c.minPrice() < 0) || (c.maxPrice() != null && c.maxPrice() < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price filters must not be negative");
        }
        if (c.minPrice() != null && c.maxPrice() != null && c.minPrice() > c.maxPrice()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minPrice must not be greater than maxPrice");
        }
        if (hasText(c.sortBy()) && !SORT_FIELDS.contains(c.sortBy().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "sortBy must be one of: id, name, price, assetType, status, owner");
        }
        if (hasText(c.direction())
                && !"asc".equalsIgnoreCase(c.direction().trim())
                && !"desc".equalsIgnoreCase(c.direction().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "direction must be asc or desc");
        }
    }

    private Sort buildSort(AssetSearchCriteria c) {
        String field = hasText(c.sortBy()) ? c.sortBy().trim() : "id";
        Sort.Direction direction = hasText(c.direction()) && "desc".equalsIgnoreCase(c.direction().trim())
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, field);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static double priceOf(Asset asset) {
        return asset.getPrice() == null ? 0.0 : asset.getPrice();
    }

    private static String label(String value) {
        return hasText(value) ? value.trim().toUpperCase(Locale.ROOT) : "UNKNOWN";
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
