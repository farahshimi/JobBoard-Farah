package com.educonnect.candidat.repository;

import com.educonnect.candidat.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
}