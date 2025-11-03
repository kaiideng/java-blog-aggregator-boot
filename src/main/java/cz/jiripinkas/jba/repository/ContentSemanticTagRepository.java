package cz.jiripinkas.jba.repository;

import cz.jiripinkas.jba.entity.ContentSemanticTag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentSemanticTagRepository extends JpaRepository<ContentSemanticTag, Integer> {
    ContentSemanticTag findByTagName(String tagName);
}