package com.clinic.service;

import com.clinic.model.Patient;
import java.time.LocalDate;

/**
 * Polymorphic note decorator replacing conditional senior-citizen note branching.
 */
public interface PatientNoteDecorator {

  String decorate(String baseNote, Patient patient, LocalDate referenceDate);

  /**
   * Factory method selecting the decorator without conditional branching in callers.
   */
  static PatientNoteDecorator forOption(boolean appendSeniorNote) {
    return appendSeniorNote ? new SeniorNoteDecorator() : new PlainNoteDecorator();
  }

  /**
   * Leaves the patient note unchanged.
   */
  final class PlainNoteDecorator implements PatientNoteDecorator {

    @Override
    public String decorate(String baseNote, Patient patient, LocalDate referenceDate) {
      return baseNote;
    }
  }

  /**
   * Appends a senior tag when the patient qualifies as a senior citizen.
   */
  final class SeniorNoteDecorator implements PatientNoteDecorator {

    @Override
    public String decorate(String baseNote, Patient patient, LocalDate referenceDate) {
      if (!patient.isSeniorCitizen(referenceDate)) {
        return baseNote;
      }
      return baseNote.isEmpty() ? "Senior" : baseNote + " (Senior)";
    }
  }
}
