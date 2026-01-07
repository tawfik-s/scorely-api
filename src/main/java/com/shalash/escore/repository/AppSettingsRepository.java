package com.shalash.escore.repository;

import com.shalash.escore.domain.AppSettings;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AppSettings entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AppSettingsRepository extends JpaRepository<AppSettings, Long>, JpaSpecificationExecutor<AppSettings> {}
