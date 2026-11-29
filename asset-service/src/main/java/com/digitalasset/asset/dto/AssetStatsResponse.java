package com.digitalasset.asset.dto;

import java.util.Map;

import com.digitalasset.asset.entity.Asset;

/**
 * Dashboard statistics calculated from all stored assets.
 */
public record AssetStatsResponse(
        long totalAssets,
        double totalValue,
        double averagePrice,
        Map<String, Long> countByStatus,
        Map<String, Long> countByType,
        Map<String, Double> valueByOwner,
        Asset mostValuableAsset) {
}
