package org.openmrs.module.ipd.web.controller;

import org.hl7.fhir.r4.model.MedicationAdministration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;
import org.openmrs.api.AdministrationService;
import org.openmrs.api.context.Context;
import org.openmrs.api.context.UserContext;
import org.openmrs.module.fhirExtension.web.mapper.TaskMapper;
import org.openmrs.module.ipd.web.contract.MedicationAdministrationAcknowledgementRequest;
import org.openmrs.module.ipd.web.contract.MedicationAdministrationNoteRequest;
import org.openmrs.module.ipd.web.contract.MedicationAdministrationRequest;
import org.openmrs.module.ipd.web.contract.MedicationAdministrationResponse;
import org.openmrs.module.ipd.web.factory.MedicationAdministrationFactory;
import org.openmrs.module.ipd.web.service.IPDMedicationAdministrationService;
import org.openmrs.module.ipd.web.util.PrivilegeConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class IPDMedicationAdministrationControllerTest {

    private static final String MEDICATION_ADMINISTRATION_UUID = "med-admin-uuid-123";

    @Mock private IPDMedicationAdministrationService ipdMedicationAdministrationService;
    @Mock private MedicationAdministrationFactory medicationAdministrationFactory;
    @Mock private TaskMapper taskMapper;
    @Mock private UserContext userContext;
    @Mock private AdministrationService administrationService;

    private IPDMedicationAdministrationController controller;
    private MockedStatic<Context> contextMock;

    @Before
    public void setUp() {
        contextMock = mockStatic(Context.class);
        contextMock.when(Context::getUserContext).thenReturn(userContext);
        contextMock.when(Context::getAdministrationService).thenReturn(administrationService);
        contextMock.when(Context::isAuthenticated).thenReturn(true);
        controller = new IPDMedicationAdministrationController(
                ipdMedicationAdministrationService, medicationAdministrationFactory, taskMapper);
    }

    @After
    public void tearDown() {
        contextMock.close();
    }

    @Test
    public void shouldReturnUnauthorizedForCreateScheduledMedicationAdministrationWhenNotAuthenticated() {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.createScheduledMedicationAdministration(
                Collections.singletonList(new MedicationAdministrationRequest()));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        verifyNoInteractions(ipdMedicationAdministrationService);
        verifyNoInteractions(medicationAdministrationFactory);
    }

    @Test
    public void shouldReturnUnauthorizedForCreateAdhocMedicationAdministrationWhenNotAuthenticated() {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.createAdhocMedicationAdministration(
                new MedicationAdministrationRequest());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        verifyNoInteractions(ipdMedicationAdministrationService);
        verifyNoInteractions(medicationAdministrationFactory);
    }

    @Test
    public void shouldReturnUnauthorizedForUpdateAdhocMedicationAdministrationWhenNotAuthenticated() {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.updateAdhocMedicationAdministration(
                MEDICATION_ADMINISTRATION_UUID, new MedicationAdministrationRequest());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        verifyNoInteractions(ipdMedicationAdministrationService);
        verifyNoInteractions(medicationAdministrationFactory);
    }

    @Test
    public void shouldReturnUnauthorizedForAddAmendmentNoteWhenNotAuthenticated() {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.addAmendmentNote(
                MEDICATION_ADMINISTRATION_UUID, new MedicationAdministrationNoteRequest());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        verifyNoInteractions(ipdMedicationAdministrationService);
    }

    @Test
    public void shouldReturnUnauthorizedForAcknowledgeMedicationAdministrationWhenNotAuthenticated() {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.acknowledgeMedicationAdministration(
                MEDICATION_ADMINISTRATION_UUID, new MedicationAdministrationAcknowledgementRequest());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        verifyNoInteractions(ipdMedicationAdministrationService);
        verifyNoInteractions(taskMapper);
    }

    @Test
    public void shouldReturnForbiddenForUpdateAdhocMedicationAdministrationWhenUserLacksPrivilege() {
        when(userContext.hasPrivilege(PrivilegeConstants.EDIT_ADHOC_MEDICATION_TASKS)).thenReturn(false);

        ResponseEntity<Object> response = controller.updateAdhocMedicationAdministration(
                MEDICATION_ADMINISTRATION_UUID, new MedicationAdministrationRequest());

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verifyNoInteractions(ipdMedicationAdministrationService);
        verifyNoInteractions(medicationAdministrationFactory);
    }

    @Test
    public void shouldReturnForbiddenForCreateScheduledMedicationAdministrationWhenUserLacksPrivilege() {
        when(userContext.hasPrivilege(PrivilegeConstants.EDIT_MEDICATION_ADMINISTRATION)).thenReturn(false);

        ResponseEntity<Object> response = controller.createScheduledMedicationAdministration(
                Collections.singletonList(new MedicationAdministrationRequest()));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verifyNoInteractions(ipdMedicationAdministrationService);
        verifyNoInteractions(medicationAdministrationFactory);
    }

    @Test
    public void shouldReturnForbiddenForCreateAdhocMedicationAdministrationWhenUserLacksPrivilege() {
        when(userContext.hasPrivilege(PrivilegeConstants.EDIT_ADHOC_MEDICATION_TASKS)).thenReturn(false);

        ResponseEntity<Object> response = controller.createAdhocMedicationAdministration(
                new MedicationAdministrationRequest());

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verifyNoInteractions(ipdMedicationAdministrationService);
        verifyNoInteractions(medicationAdministrationFactory);
    }

    @Test
    public void shouldReturnForbiddenForAddAmendmentNoteWhenUserLacksPrivilege() {
        when(userContext.hasPrivilege(PrivilegeConstants.EDIT_MEDICATION_ADMINISTRATION)).thenReturn(false);

        ResponseEntity<Object> response = controller.addAmendmentNote(
                MEDICATION_ADMINISTRATION_UUID, new MedicationAdministrationNoteRequest());

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verifyNoInteractions(ipdMedicationAdministrationService);
    }

    @Test
    public void shouldReturnForbiddenForAcknowledgeMedicationAdministrationWhenUserLacksPrivilege() {
        when(userContext.hasPrivilege(PrivilegeConstants.APPROVE_AMEND_NOTE)).thenReturn(false);

        ResponseEntity<Object> response = controller.acknowledgeMedicationAdministration(
                MEDICATION_ADMINISTRATION_UUID, new MedicationAdministrationAcknowledgementRequest());

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verifyNoInteractions(ipdMedicationAdministrationService);
        verifyNoInteractions(taskMapper);
    }

    @Test
    public void shouldReturnOkForUpdateAdhocMedicationAdministrationWhenUserHasPrivilege() {
        MedicationAdministrationRequest request = new MedicationAdministrationRequest();
        MedicationAdministration fhirMedicationAdministration = new MedicationAdministration();
        MedicationAdministrationResponse expectedResponse = new MedicationAdministrationResponse();

        when(userContext.hasPrivilege(PrivilegeConstants.EDIT_ADHOC_MEDICATION_TASKS)).thenReturn(true);
        when(ipdMedicationAdministrationService.updateAdhocMedicationAdministration(eq(MEDICATION_ADMINISTRATION_UUID), any()))
                .thenReturn(fhirMedicationAdministration);
        when(medicationAdministrationFactory.mapMedicationAdministrationToResponse(fhirMedicationAdministration))
                .thenReturn(expectedResponse);

        ResponseEntity<Object> response = controller.updateAdhocMedicationAdministration(
                MEDICATION_ADMINISTRATION_UUID, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(ipdMedicationAdministrationService).updateAdhocMedicationAdministration(MEDICATION_ADMINISTRATION_UUID, request);
    }
}
