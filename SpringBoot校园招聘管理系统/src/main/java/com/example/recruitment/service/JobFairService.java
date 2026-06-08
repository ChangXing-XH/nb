package com.example.recruitment.service;

import com.example.recruitment.entity.JobFair;

import java.util.List;

public interface JobFairService {
    List<JobFair> listAll();
    JobFair getById(Long id);
    JobFair create(JobFair jobFair);
    JobFair update(JobFair jobFair);
    boolean delete(Long id);
}
