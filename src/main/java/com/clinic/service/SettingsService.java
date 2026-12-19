package com.clinic.service;

import com.clinic.exception.ValidationException;
import com.clinic.model.ClinicSettings;
import com.clinic.repository.JsonSettingsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for loading and updating clinic configuration settings.
 */
public class SettingsService {

  private static final Logger LOG = LoggerFactory.getLogger(SettingsService.class);
  private final JsonSettingsRepository settingsRepo;

  public SettingsService(JsonSettingsRepository settingsRepo) {
    this.settingsRepo = settingsRepo;
  }

  public ClinicSettings getSettings() {
    return settingsRepo.load();
  }

  /**
   * Validates and persists updated clinic settings.
   */
  public ClinicSettings updateSettings(
      String clinicName,
      int defaultSlotMinutes,
      String currencySymbol) {
    String cleanName = InputValidator.requireNonBlank(clinicName, "Clinic name");
    if (defaultSlotMinutes < 10 || defaultSlotMinutes > 120) {
      throw new ValidationException("Default slot duration must be between 10 and 120 minutes.");
    }
    String cleanCurrency = InputValidator.requireNonBlank(currencySymbol, "Currency symbol");
    ClinicSettings settings = new ClinicSettings(cleanName, defaultSlotMinutes, cleanCurrency);
    settingsRepo.save(settings);
    LOG.info("Updated clinic settings: {}", cleanName);
    return settings;
  }
}
