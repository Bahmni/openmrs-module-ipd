package org.openmrs.module.ipd.web.controller;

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
import org.openmrs.module.ipd.web.service.IPDVisitService;
import org.openmrs.module.ipd.web.util.PrivilegeConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class IPDVisitControllerTest {

    private static final String VISIT_UUID = "visit-uuid-123";

    @Mock private IPDVisitService ipdVisitService;
    @Mock private UserContext userContext;
    @Mock private AdministrationService administrationService;

    private IPDVisitController controller;
    private MockedStatic<Context> contextMock;

    @Before
    public void setUp() {
        contextMock = mockStatic(Context.class);
        contextMock.when(Context::getUserContext).thenReturn(userContext);
        contextMock.when(Context::getAdministrationService).thenReturn(administrationService);
        contextMock.when(Context::isAuthenticated).thenReturn(true);
        controller = new IPDVisitController(ipdVisitService);
    }

    @After
    public void tearDown() {
        contextMock.close();
    }

    @Test
    public void shouldReturnUnauthorizedForGetVisitWiseMedicationsWhenNotAuthenticated() throws Exception {
        contextMock.when(Context::isAuthenticated).thenReturn(false);

        ResponseEntity<Object> response = controller.getVisitWiseMedications(VISIT_UUID, null);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Basic realm=\"OpenMRS\"", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        assertTrue(response.getBody().toString().contains("not authenticated"));
        verifyNoInteractions(ipdVisitService);
    }

    @Test
    public void shouldReturnForbiddenForGetVisitWiseMedicationsWhenUserLacksPrivilege() throws Exception {
        when(userContext.hasPrivilege(PrivilegeConstants.GET_MEDICATION_ADMINISTRATIONS)).thenReturn(false);

        ResponseEntity<Object> response = controller.getVisitWiseMedications(VISIT_UUID, null);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verifyNoInteractions(ipdVisitService);
    }
}
