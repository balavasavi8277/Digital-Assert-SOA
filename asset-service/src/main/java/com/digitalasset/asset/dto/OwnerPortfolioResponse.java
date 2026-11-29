package com.digitalasset.asset.dto;

import java.util.List;

import com.digitalasset.asset.client.UserDirectoryClient.OwnerStatus;
import com.digitalasset.asset.entity.Asset;

/**
 * Assets owned by one user together with the result of verifying that user in User Service.
 */
public record OwnerPortfolioResponse(
        String owner,
        OwnerStatus ownerStatus,
        int assetCount,
        double totalValue,
        List<Asset> assets) {
}
