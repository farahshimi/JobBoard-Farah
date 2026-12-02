package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.repository.ApplicationRepository;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository repository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    // CREATE
    public CandidatureResponse create(CandidatureRequest request) {

        if (request.candidateId() == null || request.jobId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "candidateId et jobId obligatoires");
        }

        validateMotivation(request.motivation());

        LocalDate date = request.applicationDate() == null
                ? LocalDate.now()
                : request.applicationDate();

        validateDate(date);

        Candidate candidate =
                candidatClient.findById(request.candidateId());

        JobResponse job =
                jobClient.findById(request.jobId());

        if (!Boolean.TRUE.equals(job.available())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Offre non disponible");
        }

        if (repository.existsByCandidateIdAndJobId(
                request.candidateId(), request.jobId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Candidature deja existante");
        }

        Application application = new Application();

        application.setCandidateId(request.candidateId());
        application.setJobId(request.jobId());
        application.setMotivation(request.motivation());
        application.setApplicationDate(date);

        try {
            application = repository.saveAndFlush(application);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Conflit lors de l'enregistrement");
        }

        return new CandidatureResponse(
                application.getId(),
                application.getMotivation(),
                application.getApplicationDate(),
                candidate,
                job
        );
    }

    // READ ALL + FILTRES
    public List<Application> findAll(Long candidateId, Long jobId) {

        if (candidateId != null && jobId != null) {
            return repository.findByCandidateIdAndJobId(candidateId, jobId);
        }

        if (candidateId != null) {
            return repository.findByCandidateId(candidateId);
        }

        if (jobId != null) {
            return repository.findByJobId(jobId);
        }

        return repository.findAll();
    }

    // READ BY ID
    public CandidatureResponse findById(Long id) {
        return toResponse(getApplication(id));
    }

    // UPDATE
    public CandidatureResponse update(Long id,
                                      CandidatureRequest request) {

        Application application = getApplication(id);

        if (request.motivation() != null) {
            validateMotivation(request.motivation());
            application.setMotivation(request.motivation());
        }

        if (request.applicationDate() != null) {
            validateDate(request.applicationDate());
            application.setApplicationDate(request.applicationDate());
        }

        Candidate candidate =
                candidatClient.findById(application.getCandidateId());

        JobResponse job =
                jobClient.findById(application.getJobId());

        Application saved = repository.save(application);

        return new CandidatureResponse(
                saved.getId(),
                saved.getMotivation(),
                saved.getApplicationDate(),
                candidate,
                job
        );
    }

    // DELETE
    public void delete(Long id) {
        repository.delete(getApplication(id));
    }

    private Application getApplication(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"));
    }

    private CandidatureResponse toResponse(Application application) {

        Candidate candidate =
                candidatClient.findById(application.getCandidateId());

        JobResponse job =
                jobClient.findById(application.getJobId());

        return new CandidatureResponse(
                application.getId(),
                application.getMotivation(),
                application.getApplicationDate(),
                candidate,
                job
        );
    }

    private void validateMotivation(String motivation) {

        if (motivation == null || motivation.isBlank()
                || motivation.length() > 2000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Motivation obligatoire, maximum 2000 caracteres");
        }
    }

    private void validateDate(LocalDate date) {

        if (date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date de candidature future interdite");
        }
    }
}