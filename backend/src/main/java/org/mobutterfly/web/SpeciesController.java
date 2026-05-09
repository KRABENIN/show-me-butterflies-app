package org.mobutterfly.web;

import lombok.RequiredArgsConstructor;
import org.mobutterfly.model.ButterflyFamily;
import org.mobutterfly.model.Species;
import org.mobutterfly.repository.ButterflyFamilyRepository;
import org.mobutterfly.repository.SpeciesRepository;
import org.mobutterfly.service.INaturalistService;
import org.mobutterfly.web.dto.SpeciesDto;
import org.mobutterfly.web.dto.SpeciesPhotoDto;
import org.mobutterfly.web.mapper.SpeciesMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SpeciesController {

    private final SpeciesRepository speciesRepo;
    private final ButterflyFamilyRepository familyRepo;
    private final INaturalistService iNaturalistService;

    @GetMapping("/families")
    public List<ButterflyFamily> listFamilies() {
        return familyRepo.findAll();
    }

    @GetMapping("/species")
    @Transactional(readOnly = true)
    public Page<SpeciesDto> listSpecies(
            @RequestParam(name = "familyId", required = false) Long familyId,
            @RequestParam(name = "family", required = false) String familyName,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageRequest pr = PageRequest.of(page, Math.min(size, 100));

        Page<org.mobutterfly.model.Species> p =
                familyId != null ? speciesRepo.findByFamily_Id(familyId, pr) :
                (familyName != null && !familyName.isBlank()) ? speciesRepo.findByFamily_FamilyNameIgnoreCase(familyName, pr) :
                (query != null && !query.isBlank()) ? speciesRepo.findByCommonNameContainingIgnoreCaseOrScientificNameContainingIgnoreCase(query, query, pr) :
                speciesRepo.findAll(pr);

        return p.map(SpeciesMapper::toDto);
    }

    @GetMapping("/species/{id}")
    @Transactional(readOnly = true)
    public SpeciesDto getOne(@PathVariable UUID id) {
        var s = speciesRepo.findById(id).orElseThrow();
        // accessing s.getFamily() is safe because @EntityGraph on findById isn't applied,
        // but this method is transactional so the session is open.
        return SpeciesMapper.toDto(s);
    }

    /**
     * GET /api/species/{id}/photos
     * Fetches photos for the species from iNaturalist using the species' scientific name.
     * Results are cached in INaturalistService for 24 hours.
     */
    @GetMapping("/species/{id}/photos")
    @Transactional(readOnly = true)
    public List<SpeciesPhotoDto> getSpeciesPhotos(@PathVariable UUID id) {
        Species species = speciesRepo.findById(id).orElseThrow();
        return iNaturalistService.getPhotosForSpecies(species.getScientificName());
    }

    /**
     * GET /api/species/{id}/morphs
     * Returns color/seasonal/subspecies morphs for a species (from V21/V22 migration data).
     */
    @GetMapping("/species/{id}/morphs")
    @Transactional(readOnly = true)
    public List<SpeciesDto> getSpeciesMorphs(@PathVariable UUID id) {
        // Verify species exists (returns 404 if not)
        speciesRepo.findById(id).orElseThrow();
        return speciesRepo.findMorphsByParentId(id)
                .stream()
                .map(SpeciesMapper::toDto)
                .toList();
    }
}