package org.openmrs.module.ipd.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.openmrs.api.context.Context;
import org.openmrs.module.ipd.api.model.*;
import org.openmrs.module.ipd.web.contract.IPDPatientDetailsResponse;
import org.openmrs.module.ipd.web.contract.IPDWardPatientSummaryResponse;
import org.openmrs.module.ipd.web.service.IPDWardService;
import org.openmrs.module.ipd.web.util.PrivilegeConstants;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.RestUtil;
import org.openmrs.module.webservices.rest.web.v1_0.controller.BaseRestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Controller
@RequestMapping(value = "/rest/" + RestConstants.VERSION_1 + "/ipd/wards")
@Slf4j
public class IPDWardController extends BaseRestController {

    private IPDWardService ipdWardService;

    @Autowired
    public IPDWardController(IPDWardService ipdWardService) {
        this.ipdWardService = ipdWardService;
    }

    @RequestMapping(value = "{wardUuid}/summary",method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Object> getIPDWardPatientStats (@PathVariable("wardUuid") String wardUuid,
                                                          @RequestParam(value = "providerUuid") String providerUuid) throws ParseException {
        if (!Context.isAuthenticated()) {
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"OpenMRS\"");
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User is not authenticated"), responseHeaders, UNAUTHORIZED);
        }
        if (!Context.getUserContext().hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)) {
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User doesn't have the following privilege " + PrivilegeConstants.GET_IPD_WARD_PATIENTS), FORBIDDEN);
        }
        WardPatientsSummary wardPatientsSummary = ipdWardService.getIPDWardPatientSummary(wardUuid, providerUuid);
        return new ResponseEntity<>(IPDWardPatientSummaryResponse.createFrom(wardPatientsSummary), OK);
    }

    @RequestMapping(value = "{wardUuid}/patients", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Object> getIPDWardPatient(@PathVariable("wardUuid") String wardUuid,
                                                           @RequestParam(value = "offset") Integer offset,
                                                           @RequestParam (value = "limit") Integer limit,
                                                    @RequestParam(value = "sortBy", required = false) String sortBy) throws ParseException {
        if (!Context.isAuthenticated()) {
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"OpenMRS\"");
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User is not authenticated"), responseHeaders, UNAUTHORIZED);
        }
        try {
            if (!Context.getUserContext().hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)) {
                return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User doesn't have the following privilege " + PrivilegeConstants.GET_IPD_WARD_PATIENTS), FORBIDDEN);
            }
            IPDPatientDetails ipdPatientDetails = ipdWardService.getIPDPatientByWard(wardUuid,offset,limit,sortBy);
            return new ResponseEntity<>(IPDPatientDetailsResponse.createFrom(ipdPatientDetails), OK);
        } catch (Exception e) {
            log.error("Runtime error while trying to fetch ward patients", e);
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(e, e.getMessage()), BAD_REQUEST);
        }
    }

    @RequestMapping(value = "{wardUuid}/myPatients", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Object> getIPDWardPatientsForProvider(@PathVariable("wardUuid") String wardUuid,
                                                                @RequestParam(value = "providerUuid") String providerUuid,
                                                                @RequestParam(value = "offset") Integer offset,
                                                                @RequestParam (value = "limit") Integer limit,
                                                                @RequestParam(value = "sortBy", required = false) String sortBy)  throws ParseException {
        if (!Context.isAuthenticated()) {
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"OpenMRS\"");
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User is not authenticated"), responseHeaders, UNAUTHORIZED);
        }
        try {
            if (!Context.getUserContext().hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)) {
                return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User doesn't have the following privilege " + PrivilegeConstants.GET_IPD_WARD_PATIENTS), FORBIDDEN);
            }
            IPDPatientDetails ipdPatientDetails = ipdWardService.getIPDPatientsByWardAndProvider(wardUuid, providerUuid, offset, limit, sortBy);
            return new ResponseEntity<>(IPDPatientDetailsResponse.createFrom(ipdPatientDetails), OK);
        } catch (Exception e) {
            log.error("Runtime error while trying to fetch ward patients for provider", e);
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(e, e.getMessage()), BAD_REQUEST);
        }
    }

    @RequestMapping(value = "{wardUuid}/patients/search", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Object> searchIPDWardPatient(@PathVariable("wardUuid") String wardUuid,
                                                    @RequestParam(value = "offset") Integer offset,
                                                    @RequestParam (value = "limit") Integer limit,
                                                       @RequestParam(value = "searchKeys") List<String> searchKeys,
                                                       @RequestParam(value = "searchValue") String searchValue,
                                                       @RequestParam(value = "sortBy", required = false) String sortBy) throws ParseException {
        if (!Context.isAuthenticated()) {
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"OpenMRS\"");
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User is not authenticated"), responseHeaders, UNAUTHORIZED);
        }
        try {
            if (!Context.getUserContext().hasPrivilege(PrivilegeConstants.GET_IPD_WARD_PATIENTS)) {
                return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User doesn't have the following privilege " + PrivilegeConstants.GET_IPD_WARD_PATIENTS), FORBIDDEN);
            }
            IPDPatientDetails ipdPatientDetails = ipdWardService.searchIPDPatientsInWard(wardUuid,searchKeys,searchValue,offset,limit,sortBy);
            return new ResponseEntity<>(IPDPatientDetailsResponse.createFrom(ipdPatientDetails), OK);
        } catch (Exception e) {
            log.error("Runtime error while trying to search ward patients", e);
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(e, e.getMessage()), BAD_REQUEST);
        }
    }

}
