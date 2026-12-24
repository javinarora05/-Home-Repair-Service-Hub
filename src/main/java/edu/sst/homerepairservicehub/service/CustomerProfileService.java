package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerProfileService {

    private final CustomerProfileRepository repository;

    public CustomerProfileService(CustomerProfileRepository repository) {
        this.repository = repository;
    }

    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        checkEmailIsFree(request.email(), null);

        CustomerProfile profile = new CustomerProfile();
        profile.setName(request.name());
        profile.setEmail(request.email());
        profile.setDescription(request.description());
        profile.setTags(request.tags());
        return toResponse(repository.save(profile));
    }

    public List<CustomerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public CustomerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    // PUT: overwrite every editable field
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = getProfile(id);
        checkEmailIsFree(request.email(), id);

        profile.setName(request.name());
        profile.setEmail(request.email());
        profile.setDescription(request.description());
        profile.setTags(request.tags());
        return toResponse(repository.save(profile));
    }

    // PATCH: change only the fields that were sent
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = getProfile(id);

        if (request.name() != null) {
            profile.setName(request.name());
        }
        if (request.email() != null) {
            checkEmailIsFree(request.email(), id);
            profile.setEmail(request.email());
        }
        if (request.description() != null) {
            profile.setDescription(request.description());
        }
        if (request.tags() != null) {
            profile.setTags(request.tags());
        }
        return toResponse(repository.save(profile));
    }

    public List<CustomerProfileResponse> searchByTag(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag must not be blank");
        }
        return repository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    private CustomerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found: " + id));
    }

    // A profile may keep its own email, so we compare IDs. For a new profile the ID is null.
    private void checkEmailIsFree(String email, Long currentId) {
        Optional<CustomerProfile> existing = repository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use: " + email);
        }
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getDescription(),
                profile.getTags());
    }
}
