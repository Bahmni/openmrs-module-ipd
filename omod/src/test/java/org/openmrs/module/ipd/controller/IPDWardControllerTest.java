package org.openmrs.module.ipd.controller;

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
import org.openmrs.module.ipd.api.model.IPDPatientDetails;
import org.openmrs.module.ipd.api.model.WardPatientsSummary;
import org.openmrs.module.ipd.web.controller.IPDWardController;
import org.openmrs.module.ipd.web.service.IPDWardService;
import org.openmrs.module.ipd.web.util.PrivilegeConstants;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
public class IPDWardControllerTest {

    private static final String WARD_UUID = "ward-uuid";
    private static final String PROVIDER_UUID = "provider-uuid";

    @Mock
    private IPDWardService ipdWardService;

    @Mock
    private UserContext userContext;

    @Mock
    private AdministrationService administrationService;

    private IPDWardController controller;
    private MockedStatic<Context> contextMock;

    @Before
    public void setUp() {
        controller = new IPDWardController(ipdWardService);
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
    public void getIPDWardPatientStats_whenNotAuthenticated_returnsUnauthorized() throws Exception {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.getIPDWardPatientStats(WARD_UUID, PROVIDER_UUID);

        assertUnauthorized(response);
        verifyNoInteractions(ipdWardService);
    }

    @Test
    public void getIPDWardPatient_whenNotAuthenticated_returnsUnauthorized() throws Exception {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.getIPDWardPatient(WARD_UUID, 0, 10, null);

        assertUnauthorized(response);
        verifyNoInteractions(ipdWardService);
    }

    @Test
    public void getIPDWardPatientsForProvider_whenNotAuthenticated_returnsUnauthorized() throws Exception {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.getIPDWardPatientsForProvider(WARD_UUID, PROVIDER_UUID, 0, 10, null);

        assertUnauthorized(response);
        verifyNoInteractions(ipdWardService);
    }

    @Test
    public void searchIPDWardPatient_whenNotAuthenticated_returnsUnauthorized() throws Exception {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.searchIPDWardPatient(WARD_UUID, 0, 10,
                Collections.singletonList("patientName"), "Jane", null);

        assertUnauthorized(response);
        verifyNoInteractions(ipdWardService);
    }

    @Test
    public void getIPDWardPatientStats_withoutPrivilege_returnsForbidden() throws Exception {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)).thenReturn(false);

        ResponseEntity<Object> response = controller.getIPDWardPatientStats(WARD_UUID, PROVIDER_UUID);

        assertForbidden(response);
        verifyNoInteractions(ipdWardService);
    }

    @Test
    public void getIPDWardPatient_withoutPrivilege_returnsForbidden() throws Exception {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)).thenReturn(false);

        ResponseEntity<Object> response = controller.getIPDWardPatient(WARD_UUID, 0, 10, null);

        assertForbidden(response);
        verifyNoInteractions(ipdWardService);
    }

    @Test
    public void getIPDWardPatientsForProvider_withoutPrivilege_returnsForbidden() throws Exception {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)).thenReturn(false);

        ResponseEntity<Object> response = controller.getIPDWardPatientsForProvider(WARD_UUID, PROVIDER_UUID, 0, 10, null);

        assertForbidden(response);
        verifyNoInteractions(ipdWardService);
    }

    @Test
    public void searchIPDWardPatient_withoutPrivilege_returnsForbidden() throws Exception {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)).thenReturn(false);

        ResponseEntity<Object> response = controller.searchIPDWardPatient(WARD_UUID, 0, 10,
                Collections.singletonList("patientName"), "Jane", null);

        assertForbidden(response);
        verifyNoInteractions(ipdWardService);
    }

    @Test
    public void getIPDWardPatient_withPrivilege_returnsRoster() throws Exception {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)).thenReturn(true);
        when(ipdWardService.getIPDPatientByWard(WARD_UUID, 0, 10, null))
                .thenReturn(new IPDPatientDetails(Collections.emptyList(), 0));

        ResponseEntity<Object> response = controller.getIPDWardPatient(WARD_UUID, 0, 10, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ipdWardService).getIPDPatientByWard(WARD_UUID, 0, 10, null);
    }

    @Test
    public void getIPDWardPatientStats_withPrivilege_returnsSummary() throws Exception {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)).thenReturn(true);
        when(ipdWardService.getIPDWardPatientSummary(WARD_UUID, PROVIDER_UUID))
                .thenReturn(new WardPatientsSummary(0L, 0L));

        ResponseEntity<Object> response = controller.getIPDWardPatientStats(WARD_UUID, PROVIDER_UUID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ipdWardService).getIPDWardPatientSummary(WARD_UUID, PROVIDER_UUID);
    }

    private void assertForbidden(ResponseEntity<Object> response) {
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertTrue(response.getBody().toString().contains(PrivilegeConstants.GET_IPD_WARD_PATIENTS));
    }

    private void assertUnauthorized(ResponseEntity<Object> response) {
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        assertTrue(response.getBody().toString().contains("not authenticated"));
    }
}
