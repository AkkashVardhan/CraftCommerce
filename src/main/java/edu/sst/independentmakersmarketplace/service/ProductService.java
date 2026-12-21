package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(ProductRepository productRepository, SellerProfileRepository sellerProfileRepository) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        Product product = new Product();
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setTags(cleanTags(request.tags()));
        product.setOwner(getOwner(request.ownerId()));
        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getProduct(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = getProduct(id);
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setTags(cleanTags(request.tags()));
        product.setOwner(getOwner(request.ownerId()));
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = getProduct(id);

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product name cannot be blank");
            }
            product.setName(request.getName().trim());
        }

        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }

        if (request.getTags() != null) {
            if (request.getTags().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one tag is required");
            }
            product.setTags(cleanTags(request.getTags()));
        }

        if (request.getOwnerId() != null) {
            product.setOwner(getOwner(request.getOwnerId()));
        }

        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        }
        return productRepository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId);
        return productRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private SellerProfile getOwner(Long ownerId) {
        return sellerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found"));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                Set.copyOf(product.getTags()), product.getOwner().getId(), product.getOwner().getShopName());
    }

    private Set<String> cleanTags(Set<String> tags) {
        return tags.stream().map(String::trim).filter(tag -> !tag.isEmpty()).collect(Collectors.toSet());
    }
}