package com.shashank.jobautomation.repository;

import com.shashank.jobautomation.entity.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<MatchResult, Long> {

    List<MatchResult> findAllByResumeId(Long resumeId);

    List<MatchResult> findAllByJobDescriptionId(Long jobDescriptionId);

    Optional<MatchResult> findByResumeIdAndJobDescriptionId(Long resumeId, Long jobDescriptionId);

    List<MatchResult> findAllByResumeUserId(Long userId);

    List<MatchResult> findAllByResumeUserIdAndMatchScoreGreaterThanEqual(Long userId, Double minScore);
}
