package com.digitalasset.asset;

import com.digitalasset.asset.entity.Asset;
import com.digitalasset.asset.repository.AssetRepository;
import com.digitalasset.asset.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:asset-review2;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "eureka.client.enabled=false",
    "app.jwt.secret=Review2IntegrationTestSecretKeyMustBeLongEnough123456"
})
class AssetServiceIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired AssetRepository assets;
    @Autowired JwtService jwt;

    @BeforeEach
    void cleanDatabase() {
        assets.deleteAll();
    }

    private String token(String role) {
        return jwt.generateToken("review-" + role.toLowerCase(), role);
    }

    private String validAssetJson(String name) {
        return "{\"name\":\"" + name + "\",\"description\":\"Review test asset\","
            + "\"assetType\":\"DOCUMENT\",\"owner\":\"reviewuser\","
            + "\"licenseType\":\"INTERNAL\",\"price\":1500.0,\"status\":\"ACTIVE\"}";
    }

    @Test
    void adminCanCreateReadUpdateAndDeleteAsset() throws Exception {
        String admin = token("ADMIN");
        String created = mvc.perform(post("/api/assets").header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON).content(validAssetJson("Test Asset")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Test Asset"))
            .andReturn().getResponse().getContentAsString();

        Long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(created).get("id").asLong();

        mvc.perform(get("/api/assets/" + id).header("Authorization", "Bearer " + admin))
            .andExpect(status().isOk()).andExpect(jsonPath("$.assetType").value("DOCUMENT"));

        mvc.perform(get("/api/assets").header("Authorization", "Bearer " + admin))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));

        mvc.perform(put("/api/assets/" + id).header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON).content(validAssetJson("Updated Asset")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated Asset"));

        mvc.perform(delete("/api/assets/" + id).header("Authorization", "Bearer " + admin))
            .andExpect(status().isNoContent());
        assertThat(assets.existsById(id)).isFalse();
    }

    @Test
    void userCanReadButCannotModifyAssets() throws Exception {
        Asset asset = new Asset();
        asset.setName("Read Only Asset");
        asset.setDescription("User read test");
        asset.setAssetType("DOCUMENT");
        asset.setOwner("reviewuser");
        asset.setLicenseType("INTERNAL");
        asset.setPrice(100.0);
        asset.setStatus("ACTIVE");
        asset = assets.save(asset);

        String user = token("USER");
        mvc.perform(get("/api/assets").header("Authorization", "Bearer " + user))
            .andExpect(status().isOk());
        mvc.perform(post("/api/assets").header("Authorization", "Bearer " + user)
                .contentType(MediaType.APPLICATION_JSON).content(validAssetJson("Forbidden Asset")))
            .andExpect(status().isForbidden());
    }

    @Test
    void invalidTokenAndInvalidAssetAreRejected() throws Exception {
        mvc.perform(get("/api/assets").header("Authorization", "Bearer invalid"))
            .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/assets").header("Authorization", "Bearer " + token("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"assetType\":\"DOCUMENT\",\"owner\":\"x\",\"price\":-1,\"status\":\"ACTIVE\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void missingAssetReturnsNotFound() throws Exception {
        mvc.perform(get("/api/assets/99999").header("Authorization", "Bearer " + token("USER")))
            .andExpect(status().isNotFound());
    }
}
