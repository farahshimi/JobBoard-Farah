package com.educonnect.job.service;

import com.educonnect.job.entity.Job;
import com.educonnect.job.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // Recuperer toutes les offres
    public List<Job> findAll() {
        return jobRepository.findAll();
    }

    // Recuperer une offre par ID
    public Job findById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job introuvable"
                ));
    }

    // Ajouter une offre
    public Job create(Job job) {
        job.setId(null);
        return jobRepository.save(job);
    }

    // Modifier la disponibilite
    public Job updateAvailability(Long id, Boolean available) {
        Job job = findById(id);
        job.setAvailable(available);
        return jobRepository.save(job);
    }
}