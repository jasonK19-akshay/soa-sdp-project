package com.klef.ms.sdp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.entity.Access;

@Repository
public interface AccessRepository
        extends JpaRepository<Access, Long>
{
    List<Access> findByUserId(Long userId);

    List<Access> findByContentId(Long contentId);

    Optional<Access> findByUserIdAndContentId(
            Long userId,
            Long contentId);
}