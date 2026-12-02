package com.educonnect.candidat;

import com.educonnect.candidat.entity.Candidate;
import com.educonnect.candidat.service.CandidateService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping({"/candidats", "/mic1/candidates"})
public class CandidatController {

    private final CandidateService candidateService;

    public CandidatController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    public List<Map<String, Object>> lister() {
        return candidateService.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        return toResponse(candidateService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(@RequestBody Candidate candidate) {
        return toResponse(candidateService.create(candidate));
    }

    private Map<String, Object> toResponse(Candidate candidate) {
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("id", candidate.getId());
        response.put("firstname", candidate.getFirstname());
        response.put("lastname", candidate.getLastname());
        response.put("email", candidate.getEmail());

        if (candidate.getAddress() != null) {
            Map<String, Object> address = new LinkedHashMap<>();

            address.put("id", candidate.getAddress().getId());
            address.put("street", candidate.getAddress().getStreet());
            address.put("houseNumber", candidate.getAddress().getHouseNumber());
            address.put("zipCode", candidate.getAddress().getZipCode());
            address.put("candidateId", candidate.getId());

            response.put("address", address);
        } else {
            response.put("address", null);
        }

        return response;
    }
}