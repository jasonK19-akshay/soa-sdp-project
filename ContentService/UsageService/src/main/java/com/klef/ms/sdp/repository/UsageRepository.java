package com.klef.ms.sdp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.entity.Usage;

@Repository
public interface UsageRepository extends JpaRepository<Usage, Long> {

    List<Usage> findByUserIdOrderByStartTimeDesc(Long userId);

    List<Usage> findByContentIdOrderByStartTimeDesc(Long contentId);

    List<Usage> findByUserIdAndContentIdOrderByStartTimeDesc(
            Long userId,
            Long contentId
    );

}