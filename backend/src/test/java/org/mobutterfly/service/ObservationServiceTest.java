package org.mobutterfly.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mobutterfly.exception.ForbiddenException;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Observation;
import org.mobutterfly.model.Species;
import org.mobutterfly.model.Survey;
import org.mobutterfly.model.User;
import org.mobutterfly.repository.ObservationFlagRepository;
import org.mobutterfly.repository.ObservationRepository;
import org.mobutterfly.repository.ProjectRepository;
import org.mobutterfly.repository.SpeciesRepository;
import org.mobutterfly.repository.SurveyRepository;
import org.mobutterfly.web.dto.CreateObservationRequest;
import org.mobutterfly.web.dto.ObservationDto;
import org.mobutterfly.web.dto.UpdateObservationRequest;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ObservationService.
 */
@ExtendWith(MockitoExtension.class)
class ObservationServiceTest {

    @Mock private ObservationRepository observationRepository;
    @Mock private ObservationFlagRepository flagRepository;
    @Mock private SurveyRepository surveyRepository;
    @Mock private SpeciesRepository speciesRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private GroupService groupService;

    @InjectMocks
    private ObservationService observationService;

    private UUID userId;
    private UUID surveyId;
    private UUID observationId;
    private UUID speciesId;

    private User testUser;
    private Survey testSurvey;
    private Species testSpecies;
    private Observation testObservation;

    @BeforeEach
    void setUp() {
        userId      = UUID.randomUUID();
        surveyId    = UUID.randomUUID();
        observationId = UUID.randomUUID();
        speciesId   = UUID.randomUUID();

        testUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .passwordHash("hash")
                .build();

        testSurvey = Survey.builder()
                .id(surveyId)
                .clientUuid("survey-client-uuid")
                .user(testUser)
                .startedAt(Instant.now())
                .build();

        testSpecies = Species.builder()
                .id(speciesId)
                .commonName("Monarch")
                .scientificName("Danaus plexippus")
                .build();

        testObservation = Observation.builder()
                .id(observationId)
                .clientUuid("obs-client-uuid")
                .survey(testSurvey)
                .species(testSpecies)
                .count(3)
                .observedAt(Instant.now())
                .verificationStatus(Observation.STATUS_UNREVIEWED)
                .build();
    }

    // -----------------------------------------------------------------------
    // createOrGet
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("createOrGet - creates new observation when clientUuid not found")
    void createOrGet_createsNew_whenNotFound() {
        CreateObservationRequest request = CreateObservationRequest.builder()
                .clientUuid("obs-client-uuid")
                .speciesId(speciesId)
                .count(3)
                .observedAt(Instant.now())
                .build();

        when(surveyRepository.findById(surveyId)).thenReturn(Optional.of(testSurvey));
        when(observationRepository.findByClientUuidAndSurvey_Id("obs-client-uuid", surveyId))
                .thenReturn(Optional.empty());
        when(speciesRepository.findById(speciesId)).thenReturn(Optional.of(testSpecies));
        when(observationRepository.save(any())).thenReturn(testObservation);
        when(flagRepository.countByObservation_IdAndResolvedAtIsNull(any())).thenReturn(0L);

        ObservationDto result = observationService.createOrGet(userId, surveyId.toString(), request);

        assertThat(result).isNotNull();
        assertThat(result.getCount()).isEqualTo(3);
        verify(observationRepository).save(any(Observation.class));
    }

    @Test
    @DisplayName("createOrGet - returns existing when clientUuid already exists (idempotent)")
    void createOrGet_returnsExisting_whenClientUuidFound() {
        CreateObservationRequest request = CreateObservationRequest.builder()
                .clientUuid("obs-client-uuid")
                .speciesId(speciesId)
                .count(3)
                .build();

        when(surveyRepository.findById(surveyId)).thenReturn(Optional.of(testSurvey));
        when(observationRepository.findByClientUuidAndSurvey_Id("obs-client-uuid", surveyId))
                .thenReturn(Optional.of(testObservation));
        when(flagRepository.countByObservation_IdAndResolvedAtIsNull(any())).thenReturn(0L);

        ObservationDto result = observationService.createOrGet(userId, surveyId.toString(), request);

        assertThat(result.getId()).isEqualTo(observationId);
        verify(observationRepository, never()).save(any());
    }

    @Test
    @DisplayName("createOrGet - throws ForbiddenException when user does not own survey")
    void createOrGet_throwsForbidden_whenNotOwner() {
        UUID otherUserId = UUID.randomUUID();
        CreateObservationRequest request = CreateObservationRequest.builder()
                .clientUuid("obs-client-uuid")
                .speciesId(speciesId)
                .count(1)
                .build();

        when(surveyRepository.findById(surveyId)).thenReturn(Optional.of(testSurvey));

        assertThatThrownBy(() -> observationService.createOrGet(otherUserId, surveyId.toString(), request))
                .isInstanceOf(ForbiddenException.class);

        verify(observationRepository, never()).save(any());
    }

    @Test
    @DisplayName("createOrGet - throws NotFoundException when survey not found")
    void createOrGet_throwsNotFound_whenSurveyNotFound() {
        CreateObservationRequest request = CreateObservationRequest.builder()
                .clientUuid("obs-client-uuid")
                .speciesId(speciesId)
                .count(1)
                .build();

        when(surveyRepository.findById(surveyId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> observationService.createOrGet(userId, surveyId.toString(), request))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Survey not found");
    }

    // -----------------------------------------------------------------------
    // updateObservation
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("updateObservation - updates count and notes")
    void updateObservation_updatesFields() {
        UpdateObservationRequest request = UpdateObservationRequest.builder()
                .count(7)
                .notes("Updated notes")
                .build();

        when(observationRepository.findByIdWithSurveyAndSpecies(observationId))
                .thenReturn(Optional.of(testObservation));
        when(observationRepository.save(any())).thenReturn(testObservation);
        when(flagRepository.countByObservation_IdAndResolvedAtIsNull(any())).thenReturn(0L);

        ObservationDto result = observationService.updateObservation(userId, observationId, request);

        assertThat(result).isNotNull();
        verify(observationRepository).save(any(Observation.class));
    }

    @Test
    @DisplayName("updateObservation - throws ForbiddenException when not owner")
    void updateObservation_throwsForbidden_whenNotOwner() {
        UUID otherUserId = UUID.randomUUID();
        UpdateObservationRequest request = UpdateObservationRequest.builder().count(5).build();

        when(observationRepository.findByIdWithSurveyAndSpecies(observationId))
                .thenReturn(Optional.of(testObservation));

        assertThatThrownBy(() -> observationService.updateObservation(otherUserId, observationId, request))
                .isInstanceOf(ForbiddenException.class);
    }

    // -----------------------------------------------------------------------
    // deleteObservation
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("deleteObservation - deletes when user is owner")
    void deleteObservation_deletesSuccessfully() {
        when(observationRepository.findById(observationId))
                .thenReturn(Optional.of(testObservation));

        assertThatCode(() -> observationService.deleteObservation(userId, observationId))
                .doesNotThrowAnyException();

        verify(observationRepository).delete(testObservation);
    }

    @Test
    @DisplayName("deleteObservation - throws ForbiddenException when not owner")
    void deleteObservation_throwsForbidden_whenNotOwner() {
        UUID otherUserId = UUID.randomUUID();

        when(observationRepository.findById(observationId))
                .thenReturn(Optional.of(testObservation));

        assertThatThrownBy(() -> observationService.deleteObservation(otherUserId, observationId))
                .isInstanceOf(ForbiddenException.class);

        verify(observationRepository, never()).delete(any());
    }
}
