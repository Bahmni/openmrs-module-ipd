package org.openmrs.module.ipd.controller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;
import org.openmrs.api.AdministrationService;
import org.openmrs.api.PatientService;
import org.openmrs.api.VisitService;
import org.openmrs.api.context.Context;
import org.openmrs.api.context.UserContext;
import org.openmrs.module.ipd.api.service.ScheduleService;
import org.openmrs.module.ipd.web.controller.IPDScheduleController;
import org.openmrs.module.ipd.web.service.IPDScheduleService;
import org.openmrs.module.ipd.web.util.PrivilegeConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class IPDScheduleControllerTest {

    private static final Long START_TIME = 1_700_000_000_000L;
    private static final Long END_TIME = 1_700_003_600_000L;

    @Mock
    private IPDScheduleService ipdScheduleService;

    @Mock
    private VisitService visitService;

    @Mock
    private PatientService patientService;

    @Mock
    private ScheduleService scheduleService;

    @Mock
    private UserContext userContext;

    @Mock
    private AdministrationService administrationService;

    private IPDScheduleController controller;
    private MockedStatic<Context> contextMock;

    @Before
    public void setUp() {
        controller = new IPDScheduleController(ipdScheduleService, visitService, patientService, scheduleService);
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
    public void getSlotsForPatientsAndTime_whenNotAuthenticated_returnsUnauthorized() {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.getSlotsForPatientsAndTime(
                Collections.singletonList("patient-uuid"), START_TIME, END_TIME, false, false);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        assertTrue(response.getBody().toString().contains("not authenticated"));
        verifyNoInteractions(ipdScheduleService, visitService, patientService, scheduleService);
    }

    @Test
    public void getSlotsForPatientsAndTime_withoutPrivilege_returnsForbidden() {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_MEDICATION_ADMINISTRATIONS)).thenReturn(false);

        ResponseEntity<Object> response = controller.getSlotsForPatientsAndTime(
                Collections.singletonList("patient-uuid"), START_TIME, END_TIME, false, false);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertTrue(response.getBody().toString().contains(PrivilegeConstants.GET_MEDICATION_ADMINISTRATIONS));
        verifyNoInteractions(ipdScheduleService);
    }

    @Test
    public void getSlotsForPatientsAndTime_withPrivileges_returnsSummaries() {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_MEDICATION_ADMINISTRATIONS)).thenReturn(true);
        when(userContext.hasPrivilege(PrivilegeConstants.GET_MEDICATION_TASKS)).thenReturn(true);
        when(ipdScheduleService.getSlotsForPatientListByTime(anyList(), any(LocalDateTime.class),
                any(LocalDateTime.class), any(), any())).thenReturn(Collections.emptyList());

        ResponseEntity<Object> response = controller.getSlotsForPatientsAndTime(
                Collections.singletonList("patient-uuid"), START_TIME, END_TIME, false, false);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ipdScheduleService).getSlotsForPatientListByTime(anyList(), any(LocalDateTime.class),
                any(LocalDateTime.class), any(), any());
    }
}
