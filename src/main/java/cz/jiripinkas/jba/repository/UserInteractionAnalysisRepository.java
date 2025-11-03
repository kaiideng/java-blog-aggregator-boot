package cz.jiripinkas.jba.repository;

import cz.jiripinkas.jba.entity.UserInteractionAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserInteractionAnalysisRepository extends JpaRepository<UserInteractionAnalysis, Integer> {
    List<UserInteractionAnalysis> findByUserId(Integer userId);
    List<UserInteractionAnalysis> findByItemId(Integer itemId);
    
    @Query("SELECT uia FROM UserInteractionAnalysis uia WHERE uia.user.id = :userId AND uia.interactionType = :interactionType")
    List<UserInteractionAnalysis> findByUserIdAndInteractionType(@Param("userId") Integer userId, @Param("interactionType") Integer interactionType);
    
    @Query("SELECT COUNT(uia) FROM UserInteractionAnalysis uia WHERE uia.item.id = :itemId AND uia.interactionType = :interactionType")
    Long countByItemIdAndInteractionType(@Param("itemId") Integer itemId, @Param("interactionType") Integer interactionType);
}