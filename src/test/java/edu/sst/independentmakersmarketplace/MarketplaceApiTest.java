package edu.sst.independentmakersmarketplace;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.annotation.DirtiesContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:craftcommerce-test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MarketplaceApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsProfileAndListingAndFindsThemByTagAndOwner() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Clay Studio",
                                  "email": "clay@example.test",
                                  "description": "Makes ceramic kitchenware",
                                  "tags": ["ceramics"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.shopName").value("Clay Studio"));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Glazed tea mug",
                                  "description": "Handmade blue stoneware mug",
                                  "tags": ["drinkware"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(1))
                .andExpect(jsonPath("$.ownerShopName").value("Clay Studio"));

        mockMvc.perform(get("/api/profiles/search").param("tag", "CERAMICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].shopName").value("Clay Studio"));

        mockMvc.perform(get("/api/listings/search").param("tag", "DRINKWARE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Glazed tea mug"));

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Glazed tea mug"));
    }

    @Test
    void patchChangesOnlyProvidedFieldsAndRejectsDuplicateEmail() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Clay Studio",
                                  "email": "clay@example.test",
                                  "description": "Original description",
                                  "tags": ["ceramics"]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Updated description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName").value("Clay Studio"))
                .andExpect(jsonPath("$.email").value("clay@example.test"))
                .andExpect(jsonPath("$.description").value("Updated description"));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Another Shop",
                                  "email": "clay@example.test",
                                  "description": "Another maker",
                                  "tags": ["craft"]
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void returnsNotFoundForUnknownOwnerAndEmptyArrayForNoSearchMatches() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Tea mug",
                                  "description": "A handmade mug",
                                  "tags": ["drinkware"],
                                  "ownerId": 999
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/search").param("tag", "not-found"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
