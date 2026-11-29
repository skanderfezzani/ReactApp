package com.example.backend.repository;

import com.example.backend.entity.Community;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunityRepository extends JpaRepository<Community, Long> {
    List<Community> findByOwnerId(Long ownerId);
    List<Community> findByPrivateCommunity(boolean privateCommunity);
}
