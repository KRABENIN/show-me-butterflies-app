package org.mobutterfly.service;

import org.mobutterfly.web.dto.SurveyDto;

/**
 * Wrapper returned by {@link SurveyService#createOrGet} so the controller knows whether
 * the survey was newly created (HTTP 201) or already existed (HTTP 200).
 */
public record SurveyCreateResult(SurveyDto survey, boolean created) {}
