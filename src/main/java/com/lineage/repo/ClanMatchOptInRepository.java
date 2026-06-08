package com.lineage.repo;

import com.lineage.domain.ClanMatchOptIn;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClanMatchOptInRepository extends JpaRepository<ClanMatchOptIn, Long> {

    List<ClanMatchOptIn> findByEnabledIsTrueAndSurnameIgnoreCaseAndRegionIgnoreCase(String surname, String region);
}
