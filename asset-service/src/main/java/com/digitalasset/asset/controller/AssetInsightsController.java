package com.digitalasset.asset.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digitalasset.asset.dto.AssetSearchCriteria;
import com.digitalasset.asset.dto.AssetStatsResponse;
import com.digitalasset.asset.dto.OwnerPortfolioResponse;
import com.digitalasset.asset.entity.Asset;
import com.digitalasset.asset.service.AssetInsightsService;

@RestController
@RequestMapping("/api/assets")
public class AssetInsightsController {

    private final AssetInsightsService service;

    public AssetInsightsController(AssetInsightsService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public List<Asset> search(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String assetType,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false) String owner,
                              @RequestParam(required = false) Double minPrice,
                              @RequestParam(required = false) Double maxPrice,
                              @RequestParam(required = false) String sortBy,
                              @RequestParam(required = false) String direction) {
        return service.search(new AssetSearchCriteria(keyword, assetType, status, owner,
                minPrice, maxPrice, sortBy, direction));
    }

    @GetMapping("/stats")
    public AssetStatsResponse stats() {
        return service.stats();
    }

    @GetMapping("/owner/{username}")
    public OwnerPortfolioResponse ownerPortfolio(@PathVariable String username,
                                                 @RequestHeader(value = "Authorization", required = false) String authorization) {
        return service.ownerPortfolio(username, authorization);
    }
}
