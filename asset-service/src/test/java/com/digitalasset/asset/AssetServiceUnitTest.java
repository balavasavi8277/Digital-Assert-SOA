package com.digitalasset.asset;

import com.digitalasset.asset.entity.Asset;
import com.digitalasset.asset.repository.AssetRepository;
import com.digitalasset.asset.service.AssetService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetServiceUnitTest {
    @Mock AssetRepository repository;
    @InjectMocks AssetService service;

    @Test
    void createAssetPersistsEntity() {
        Asset asset = new Asset();
        asset.setName("Design File");
        when(repository.save(asset)).thenReturn(asset);

        assertThat(service.createAsset(asset)).isSameAs(asset);
        verify(repository).save(asset);
    }

    @Test
    void updateAssetChangesAllSupportedFields() {
        Asset existing = new Asset();
        existing.setName("Old");
        existing.setDescription("Old description");
        existing.setAssetType("DOCUMENT");
        existing.setOwner("old-owner");
        existing.setLicenseType("INTERNAL");
        existing.setPrice(100.0);
        existing.setStatus("ACTIVE");
        Asset update = new Asset();
        update.setName("New");
        update.setDescription("New description");
        update.setAssetType("DESIGN");
        update.setOwner("new-owner");
        update.setLicenseType("COMMERCIAL");
        update.setPrice(250.0);
        update.setStatus("ARCHIVED");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Asset result = service.updateAsset(1L, update);

        assertThat(result.getName()).isEqualTo("New");
        assertThat(result.getDescription()).isEqualTo("New description");
        assertThat(result.getAssetType()).isEqualTo("DESIGN");
        assertThat(result.getOwner()).isEqualTo("new-owner");
        assertThat(result.getLicenseType()).isEqualTo("COMMERCIAL");
        assertThat(result.getPrice()).isEqualTo(250.0);
        assertThat(result.getStatus()).isEqualTo("ARCHIVED");
    }

    @Test
    void missingAssetReturnsNotFound() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getAssetById(404L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
