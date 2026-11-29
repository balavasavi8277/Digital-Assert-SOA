package com.digitalasset.asset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.digitalasset.asset.client.UserDirectoryClient;
import com.digitalasset.asset.client.UserDirectoryClient.OwnerStatus;
import com.digitalasset.asset.dto.AssetSearchCriteria;
import com.digitalasset.asset.dto.AssetStatsResponse;
import com.digitalasset.asset.dto.OwnerPortfolioResponse;
import com.digitalasset.asset.entity.Asset;
import com.digitalasset.asset.repository.AssetRepository;
import com.digitalasset.asset.service.AssetInsightsService;

@ExtendWith(MockitoExtension.class)
class AssetInsightsServiceUnitTest {

    @Mock AssetRepository repository;
    @Mock UserDirectoryClient userDirectory;
    @InjectMocks AssetInsightsService service;

    private Asset asset(String name, String type, String owner, double price, String status) {
        Asset a = new Asset();
        a.setName(name);
        a.setAssetType(type);
        a.setOwner(owner);
        a.setPrice(price);
        a.setStatus(status);
        return a;
    }

    private AssetSearchCriteria criteria(Double min, Double max, String sortBy, String direction) {
        return new AssetSearchCriteria(null, null, null, null, min, max, sortBy, direction);
    }

    private void assertBadRequest(Runnable action) {
        assertThatThrownBy(action::run)
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchUsesDefaultSortById() {
        Asset a = asset("Logo", "DESIGN", "meghana", 100, "ACTIVE");
        when(repository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(a));

        List<Asset> result = service.search(new AssetSearchCriteria("logo", "design", "active", "meghana", 10.0, 500.0, null, null));

        assertThat(result).containsExactly(a);
        ArgumentCaptor<Sort> sort = ArgumentCaptor.forClass(Sort.class);
        verify(repository).findAll(any(Specification.class), sort.capture());
        assertThat(sort.getValue().getOrderFor("id")).isNotNull();
        assertThat(sort.getValue().getOrderFor("id").isAscending()).isTrue();
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchSupportsDescendingSortByPrice() {
        when(repository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());

        service.search(criteria(null, null, "price", "DESC"));

        ArgumentCaptor<Sort> sort = ArgumentCaptor.forClass(Sort.class);
        verify(repository).findAll(any(Specification.class), sort.capture());
        assertThat(sort.getValue().getOrderFor("price").isDescending()).isTrue();
    }

    @Test
    void searchRejectsNegativePrice() {
        assertBadRequest(() -> service.search(criteria(-1.0, null, null, null)));
        assertBadRequest(() -> service.search(criteria(null, -5.0, null, null)));
        verifyNoInteractions(repository);
    }

    @Test
    void searchRejectsMinGreaterThanMax() {
        assertBadRequest(() -> service.search(criteria(500.0, 100.0, null, null)));
        verifyNoInteractions(repository);
    }

    @Test
    void searchRejectsUnknownSortFieldAndDirection() {
        assertBadRequest(() -> service.search(criteria(null, null, "password", null)));
        assertBadRequest(() -> service.search(criteria(null, null, "price", "sideways")));
        verifyNoInteractions(repository);
    }

    @Test
    void statsCalculatesTotalsAndBreakdowns() {
        when(repository.findAll()).thenReturn(List.of(
            asset("A", "DESIGN", "meghana", 100.0, "ACTIVE"),
            asset("B", "design", "meghana", 300.0, "active"),
            asset("C", "VIDEO", "ravi", 200.0, "ARCHIVED")));

        AssetStatsResponse stats = service.stats();

        assertThat(stats.totalAssets()).isEqualTo(3);
        assertThat(stats.totalValue()).isEqualTo(600.0);
        assertThat(stats.averagePrice()).isEqualTo(200.0);
        assertThat(stats.countByStatus()).containsEntry("ACTIVE", 2L).containsEntry("ARCHIVED", 1L);
        assertThat(stats.countByType()).containsEntry("DESIGN", 2L).containsEntry("VIDEO", 1L);
        assertThat(stats.valueByOwner()).containsEntry("MEGHANA", 400.0).containsEntry("RAVI", 200.0);
        assertThat(stats.mostValuableAsset().getName()).isEqualTo("B");
    }

    @Test
    void statsForEmptyRepositoryAreZero() {
        when(repository.findAll()).thenReturn(List.of());

        AssetStatsResponse stats = service.stats();

        assertThat(stats.totalAssets()).isZero();
        assertThat(stats.totalValue()).isZero();
        assertThat(stats.averagePrice()).isZero();
        assertThat(stats.mostValuableAsset()).isNull();
    }

    @Test
    void ownerPortfolioCombinesAssetsWithUserServiceVerification() {
        when(repository.findByOwnerIgnoreCase("meghana")).thenReturn(List.of(
            asset("A", "DESIGN", "meghana", 100.5, "ACTIVE"),
            asset("B", "VIDEO", "meghana", 200.25, "ACTIVE")));
        when(userDirectory.lookupOwner("meghana", "Bearer token")).thenReturn(OwnerStatus.VERIFIED);

        OwnerPortfolioResponse result = service.ownerPortfolio(" meghana ", "Bearer token");

        assertThat(result.owner()).isEqualTo("meghana");
        assertThat(result.ownerStatus()).isEqualTo(OwnerStatus.VERIFIED);
        assertThat(result.assetCount()).isEqualTo(2);
        assertThat(result.totalValue()).isEqualTo(300.75);
    }

    @Test
    void ownerPortfolioReportsUnknownOwner() {
        when(repository.findByOwnerIgnoreCase("ghost")).thenReturn(List.of());
        when(userDirectory.lookupOwner("ghost", null)).thenReturn(OwnerStatus.NOT_FOUND);

        OwnerPortfolioResponse result = service.ownerPortfolio("ghost", null);

        assertThat(result.ownerStatus()).isEqualTo(OwnerStatus.NOT_FOUND);
        assertThat(result.assetCount()).isZero();
    }

    @Test
    void ownerPortfolioRejectsBlankUsername() {
        assertBadRequest(() -> service.ownerPortfolio("  ", "Bearer token"));
        verifyNoInteractions(repository, userDirectory);
    }
}
