package com.cryptguard.vault.controller;

import com.cryptguard.vault.dto.PagedResponse;
import com.cryptguard.vault.dto.VaultEntryRequest;
import com.cryptguard.vault.dto.VaultEntryResponse;
import com.cryptguard.vault.dto.VaultEntryUpdateRequest;
import com.cryptguard.vault.security.CustomUserDetails;
import com.cryptguard.vault.service.VaultService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vault")
@CrossOrigin(origins = "*", maxAge = 3600)
public class VaultController {

    private final VaultService vaultService;

    public VaultController(VaultService vaultService) {
        this.vaultService = vaultService;
    }

    @GetMapping("/entries")
    public ResponseEntity<PagedResponse<VaultEntryResponse>> listEntries(
            Authentication authentication,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        
        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc") 
            ? Sort.Direction.ASC 
            : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        
        PagedResponse<VaultEntryResponse> response = vaultService.listEntries(
            userDetails.getUserId(),
            category,
            search,
            pageable
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/entries")
    public ResponseEntity<VaultEntryResponse> createEntry(
            Authentication authentication,
            @Valid @RequestBody VaultEntryRequest request
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        VaultEntryResponse response = vaultService.createEntry(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/entries/{id}")
    public ResponseEntity<VaultEntryResponse> getEntry(
            Authentication authentication,
            @PathVariable Long id
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        VaultEntryResponse response = vaultService.getEntryById(userDetails.getUserId(), id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/entries/{id}")
    public ResponseEntity<VaultEntryResponse> updateEntry(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody VaultEntryUpdateRequest request
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        VaultEntryResponse response = vaultService.updateEntry(userDetails.getUserId(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/entries/{id}")
    public ResponseEntity<Void> deleteEntry(
            Authentication authentication,
            @PathVariable Long id
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        vaultService.deleteEntry(userDetails.getUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
