package org.openmrs.module.ipd.controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;
import org.openmrs.Patient;
import org.openmrs.api.AdministrationService;
import org.openmrs.api.context.Context;
import org.openmrs.api.context.UserContext;
import org.openmrs.module.ipd.api.model.CareTeam;
import org.openmrs.module.ipd.web.contract.CareTeamRequest;
import org.openmrs.module.ipd.web.controller.IPDCareTeamController;
import org.openmrs.module.ipd.web.service.IPDCareTeamService;
import org.openmrs.module.ipd.web.util.PrivilegeConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class IPDCareTeamControllerTest {

    private static final String PATIENT_UUID = "victim-patient-uuid";

    @Mock
    private IPDCareTeamService ipdCareTeamService;

    @Mock
    private UserContext userContext;

    @Mock
    private AdministrationService administrationService;

    private IPDCareTeamController controller;
    private MockedStatic<Context> contextMock;

    @Before
    public void setUp() {
        controller = new IPDCareTeamController(ipdCareTeamService);
        contextMock = mockStatic(Context.class);
        contextMock.when(Context::getUserContext).thenReturn(userContext);
        contextMock.when(Context::getAdministrationService).thenReturn(administrationService);
        contextMock.when(Context::isAuthenticated).thenReturn(true);
        lenient().when(administrationService.getGlobalProperty(anyString(), anyString())).thenReturn(null);
    }

    @After
    public void tearDown() {
        contextMock.close();
    }

    @Test
    public void saveCareTeamParticipants_whenNotAuthenticated_returnsUnauthorized() {
        contextMock.when(Context::isAuthenticated).thenReturn(false);
        CareTeamRequest request = new CareTeamRequest(PATIENT_UUID, Collections.emptyList());

        ResponseEntity<Object> response = controller.saveCareTeamParticipants(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        assertTrue(response.getBody().toString().contains("not authenticated"));
        verifyNoInteractions(ipdCareTeamService);
    }

    @Test
    public void saveCareTeamParticipants_withoutPrivilege_returnsForbiddenAndPersistsNothing() {
        when(userContext.hasPrivilege(PrivilegeConstants.EDIT_CARE_TEAM)).thenReturn(false);
        CareTeamRequest request = new CareTeamRequest(PATIENT_UUID, Collections.emptyList());

        ResponseEntity<Object> response = controller.saveCareTeamParticipants(request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertTrue(response.getBody().toString().contains(PrivilegeConstants.EDIT_CARE_TEAM));
        verifyNoInteractions(ipdCareTeamService);
    }

    @Test
    public void saveCareTeamParticipants_withPrivilege_savesCareTeam() {
        when(userContext.hasPrivilege(PrivilegeConstants.EDIT_CARE_TEAM)).thenReturn(true);
        CareTeamRequest request = new CareTeamRequest(PATIENT_UUID, Collections.emptyList());
        when(ipdCareTeamService.saveCareTeamParticipants(request)).thenReturn(careTeam());

        ResponseEntity<Object> response = controller.saveCareTeamParticipants(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ipdCareTeamService).saveCareTeamParticipants(request);
    }

    private CareTeam careTeam() {
        Patient patient = new Patient();
        patient.setUuid(PATIENT_UUID);
        CareTeam careTeam = new CareTeam();
        careTeam.setPatient(patient);
        careTeam.setParticipants(Collections.emptySet());
        return careTeam;
    }
}
