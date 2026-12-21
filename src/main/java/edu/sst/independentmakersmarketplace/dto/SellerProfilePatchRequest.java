package edu.sst.independentmakersmarketplace.dto;

import java.util.Set;

public class SellerProfilePatchRequest {

    private String shopName;
    private String email;
    private String description;
    private Set<String> tags;

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }
}