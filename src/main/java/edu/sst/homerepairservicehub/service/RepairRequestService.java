package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RepairRequestService {

    private final RepairRequestRepository repository;
    private final CustomerProfileRepository profileRepository;

    public RepairRequestService(RepairRequestRepository repository, CustomerProfileRepository profileRepository) {
        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        RepairRequest listing = new RepairRequest();
        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setTags(request.tags());
        listing.setOwner(getOwner(request.customerId()));
        return toResponse(repository.save(listing));
    }

    public List<RepairRequestResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public RepairRequestResponse findById(Long id) {
        return toResponse(getListing(id));
    }

    // PUT: overwrite every editable field
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest listing = getListing(id);
        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setTags(request.tags());
        listing.setOwner(getOwner(request.customerId()));
        return toResponse(repository.save(listing));
    }

    // PATCH: change only the fields that were sent
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest listing = getListing(id);

        if (request.title() != null) {
            listing.setTitle(request.title());
        }
        if (request.description() != null) {
            listing.setDescription(request.description());
        }
        if (request.tags() != null) {
            listing.setTags(request.tags());
        }
        if (request.customerId() != null) {
            listing.setOwner(getOwner(request.customerId()));
        }
        return toResponse(repository.save(listing));
    }

    public List<RepairRequestResponse> searchByTag(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag must not be blank");
        }
        return repository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId); // gives 404 if the owner does not exist
        return repository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private RepairRequest getListing(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found: " + id));
    }

    private CustomerProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found: " + ownerId));
    }

    private RepairRequestResponse toResponse(RepairRequest listing) {
        return new RepairRequestResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getTags(),
                listing.getOwner().getId());
    }
}
