package com.educonnect.candidat.service;

import com.educonnect.candidat.entity.Candidate;
import com.educonnect.candidat.repository.CandidateRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;

    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    // Recuperer tous les candidats
    public List<Candidate> findAll() {
        return candidateRepository.findAll();
    }

    // Recuperer un candidat par ID
    public Candidate findById(Long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidat introuvable"
                ));
    }

    // Ajouter un candidat
    public Candidate create(Candidate candidate) {
        candidate.setId(null);

        if (candidate.getAddress() != null) {
            candidate.getAddress().setId(null);
        }

        return candidateRepository.save(candidate);
    }
}