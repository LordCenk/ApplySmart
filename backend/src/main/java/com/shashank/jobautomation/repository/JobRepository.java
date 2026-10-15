package com.shashank.jobautomation.repository;

import com.shashank.jobautomation.entity.JobDescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<JobDescription, Long> {

    List<JobDescription> findAllByUserId(Long userId);

    Optional<JobDescription> findByIdAndUserId(Long id, Long userId);

    List<JobDescription> findAllByUserIdAndCompanyNameContainingIgnoreCaseOrJobTitleContainingIgnoreCase(
        Long userId, String companyName, String jobTitle
    );

    long countByUserId(Long userId);
}
