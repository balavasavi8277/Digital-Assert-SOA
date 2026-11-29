package com.digitalasset.asset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.digitalasset.asset.client.UserDirectoryClient;
import com.digitalasset.asset.client.UserDirectoryClient.OwnerStatus;
import com.digitalasset.asset.entity.Asset;
import com.digitalasset.asset.repository.AssetRepository;
import com.digitalasset.asset.security.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:asset-insights;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "eureka.client.enabled=false",
    "app.jwt.secret=Review2IntegrationTestSecretKeyMustBeLongEnough123456"
})
class AssetInsightsIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired AssetRepository assets;
    @Autowired JwtService jwt;
    @MockitoBean UserDirectoryClient userDirectory;

    @BeforeEach
    void seed() {
        assets.deleteAll();
        save("Brand Logo", "Company logo files", "DESIGN", "meghana", 100.0, "ACTIVE");
        save("Promo Video", "Launch video", "VIDEO", "meghana", 900.0, "ACTIVE");
        save("Old Report", "Archived quarterly report", "DOCUMENT", "ravi", 50.0, "ARCHIVED");
    }

    private void save(String name, String description, String type, String owner, double price, String status) {
        Asset a = new Asset();
        a.setName(name);
        a.setDescription(description);
        a.setAssetType(type);
        a.setOwner(owner);
        a.setLicenseType("INTERNAL");
        a.setPrice(price);
        a.setStatus(status);
        assets.save(a);
    }

    private String bearer(String role) {
        return "Bearer " + jwt.generateToken("tester-" + role.toLowerCase(), role);
    }

    @Test
    void searchByKeywordIsCaseInsensitive() throws Exception {
        mvc.perform(get("/api/assets/search").param("keyword", "LOGO").header("Authorization", bearer("USER")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Brand Logo"));
    }

    @Test
    void searchCombinesTypeStatusAndPriceFilters() throws Exception {
        mvc.perform(get("/api/assets/search")
                .param("status", "active").param("minPrice", "500").param("maxPrice", "1000")
                .header("Authorization", bearer("USER")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Promo Video"));

        mvc.perform(get("/api/assets/search").param("assetType", "document").header("Authorization", bearer("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].owner").value("ravi"));
    }

    @Test
    void searchSortsByPriceDescending() throws Exception {
        mvc.perform(get("/api/assets/search").param("sortBy", "price").param("direction", "desc")
                .header("Authorization", bearer("USER")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].name").value("Promo Video"))
            .andExpect(jsonPath("$[2].name").value("Old Report"));
    }

    @Test
    void searchWithInvalidParametersReturnsBadRequest() throws Exception {
        mvc.perform(get("/api/assets/search").param("minPrice", "900").param("maxPrice", "10")
                .header("Authorization", bearer("USER")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/assets/search").param("sortBy", "password").header("Authorization", bearer("USER")))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/assets/search").param("minPrice", "abc").header("Authorization", bearer("USER")))
            .andExpect(status().isBadRequest());
    }

    @Test
    void statsSummariseStoredAssets() throws Exception {
        mvc.perform(get("/api/assets/stats").header("Authorization", bearer("USER")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalAssets").value(3))
            .andExpect(jsonPath("$.totalValue").value(1050.0))
            .andExpect(jsonPath("$.countByStatus.ACTIVE").value(2))
            .andExpect(jsonPath("$.countByStatus.ARCHIVED").value(1))
            .andExpect(jsonPath("$.countByType.DESIGN").value(1))
            .andExpect(jsonPath("$.mostValuableAsset.name").value("Promo Video"));
    }

    @Test
    void ownerPortfolioIncludesUserServiceVerification() throws Exception {
        String token = bearer("USER");
        when(userDirectory.lookupOwner("meghana", token)).thenReturn(OwnerStatus.VERIFIED);
        mvc.perform(get("/api/assets/owner/meghana").header("Authorization", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.owner").value("meghana"))
            .andExpect(jsonPath("$.ownerStatus").value("VERIFIED"))
            .andExpect(jsonPath("$.assetCount").value(2))
            .andExpect(jsonPath("$.totalValue").value(1000.0));
    }

    @Test
    void ownerPortfolioReportsUnavailableUserServiceInsteadOfFailing() throws Exception {
        String token = bearer("USER");
        when(userDirectory.lookupOwner("ravi", token)).thenReturn(OwnerStatus.UNAVAILABLE);

        mvc.perform(get("/api/assets/owner/ravi").header("Authorization", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerStatus").value("UNAVAILABLE"))
            .andExpect(jsonPath("$.assetCount").value(1));
    }

    @Test
    void newEndpointsRequireAuthentication() throws Exception {
        mvc.perform(get("/api/assets/search")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/assets/stats")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/assets/owner/meghana")).andExpect(status().isUnauthorized());
    }

    @Test
    void healthEndpointIsNotBlockedBySecurity() throws Exception {
        int statusCode = mvc.perform(get("/actuator/health")).andReturn().getResponse().getStatus();
        assertThat(statusCode).isNotEqualTo(401).isNotEqualTo(403);
    }
}
