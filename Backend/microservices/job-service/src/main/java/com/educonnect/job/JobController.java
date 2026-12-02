package com.educonnect.job;

import com.educonnect.job.entity.Job;
import com.educonnect.job.service.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/jobs", "/api/jobs", "/mic2/jobs"})
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public List<Job> lister() {
        return jobService.findAll();
    }

    @GetMapping("/{id}")
    public Job detail(@PathVariable Long id) {
        return jobService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Job create(@RequestBody Job job) {
        return jobService.create(job);
    }

    @PatchMapping("/{id}/availability")
    public Job updateAvailability(
            @PathVariable Long id,
            @RequestParam Boolean available) {

        return jobService.updateAvailability(id, available);
    }
}