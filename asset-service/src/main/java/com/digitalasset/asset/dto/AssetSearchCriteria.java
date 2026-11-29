package com.digitalasset.asset.dto;

/**
 * Optional filters for the asset search feature. Every field may be null.
 */
public record AssetSearchCriteria(
        String keyword,
        String assetType,
        String status,
        String owner,
        Double minPrice,
        Double maxPrice,
        String sortBy,
        String direction) {
}
