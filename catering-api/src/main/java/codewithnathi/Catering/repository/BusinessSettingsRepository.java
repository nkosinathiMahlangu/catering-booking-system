package codewithnathi.Catering.repository;

import codewithnathi.Catering.entity.BusinessSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data repository for the single-row {@link BusinessSettings} configuration.
 */
public interface BusinessSettingsRepository extends JpaRepository<BusinessSettings, Long> {

    /**
     * Convenience accessor for the one and only business-settings row.
     * There is only ever a single row, so we return the first element if present.
     *
     * @return the configured business settings, or empty if not yet configured
     */
    default Optional<BusinessSettings> findSingle() {
        return findAll().stream().findFirst();
    }
}
