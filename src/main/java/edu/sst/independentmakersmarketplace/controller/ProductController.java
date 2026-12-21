package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> replace(
            @PathVariable Long id,
            @Valid @RequestBody ProductReplaceRequest request
    ) {
        return ResponseEntity.ok(productService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponse> patch(
            @PathVariable Long id,
            @RequestBody ProductPatchRequest request
    ) {
        return ResponseEntity.ok(productService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(productService.searchByTag(tag));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<ProductResponse>> findByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(productService.findByOwnerId(ownerId));
    }
}