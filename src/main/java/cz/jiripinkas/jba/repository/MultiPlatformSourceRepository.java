package cz.jiripinkas.jba.repository;

import cz.jiripinkas.jba.entity.MultiPlatformSource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MultiPlatformSourceRepository extends JpaRepository<MultiPlatformSource, Integer> {
    MultiPlatformSource findByPlatformName(String platformName);
}