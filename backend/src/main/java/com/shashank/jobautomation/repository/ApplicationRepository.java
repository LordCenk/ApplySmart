package com.shashank.jobautomation.repository;

import com.shashank.jobautomation.constant.ApplicationStatus;
import com.shashank.jobautomation.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findAllByUserId(Long userId);

    Optional<Application> findByIdAndUserId(Long id, Long userId);

    List<Application> findAllByUserIdAndStatus(Long userId, ApplicationStatus status);

    List<Application> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndStatus(Long userId, ApplicationStatus status);

    long countByUserId(Long userId);
}
