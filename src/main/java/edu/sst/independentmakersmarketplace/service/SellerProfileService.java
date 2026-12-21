package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SellerProfileService {

    private final SellerProfileRepository repository;

    public SellerProfileService(SellerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String email = normalizeEmail(request.email());
        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use");
        }

        SellerProfile profile = new SellerProfile();
        profile.setShopName(request.shopName().trim());
        profile.setEmail(email);
        profile.setDescription(request.description());
        profile.setTags(cleanTags(request.tags()));

        try {
            return toResponse(repository.save(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use");
        }
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = getProfile(id);
        String email = normalizeEmail(request.email());
        checkEmail(email, id);

        profile.setShopName(request.shopName().trim());
        profile.setEmail(email);
        profile.setDescription(request.description());
        profile.setTags(cleanTags(request.tags()));

        try {
            return toResponse(repository.save(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use");
        }
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = getProfile(id);

        if (request.getShopName() != null) {
            if (request.getShopName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shop name cannot be blank");
            }
            profile.setShopName(request.getShopName().trim());
        }

        if (request.getEmail() != null) {
            if (!request.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email address");
            }
            String email = normalizeEmail(request.getEmail());
            checkEmail(email, id);
            profile.setEmail(email);
        }

        if (request.getDescription() != null) {
            profile.setDescription(request.getDescription());
        }

        if (request.getTags() != null) {
            if (request.getTags().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one tag is required");
            }
            profile.setTags(cleanTags(request.getTags()));
        }

        try {
            return toResponse(repository.save(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use");
        }
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        }
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private SellerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found"));
    }

    private void checkEmail(String email, Long profileId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(profileId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use");
            }
        });
    }

    private SellerProfileResponse toResponse(SellerProfile profile) {
        return new SellerProfileResponse(profile.getId(), profile.getShopName(), profile.getEmail(),
                profile.getDescription(), Set.copyOf(profile.getTags()));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Set<String> cleanTags(Set<String> tags) {
        return tags.stream().map(String::trim).filter(tag -> !tag.isEmpty()).collect(Collectors.toSet());
    }
}