package org.openmrs.module.ipd.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.openmrs.api.context.Context;
import org.openmrs.module.ipd.api.model.CareTeam;
import org.openmrs.module.ipd.web.contract.CareTeamRequest;
import org.openmrs.module.ipd.web.contract.CareTeamResponse;
import org.openmrs.module.ipd.web.service.IPDCareTeamService;
import org.openmrs.module.ipd.web.util.PrivilegeConstants;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.RestUtil;
import org.openmrs.module.webservices.rest.web.v1_0.controller.BaseRestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;


@Controller
@RequestMapping(value = "/rest/" + RestConstants.VERSION_1 + "/ipd/careteam")
@Slf4j
public class IPDCareTeamController extends BaseRestController {

    private final IPDCareTeamService ipdCareTeamService;

    @Autowired
    public IPDCareTeamController(IPDCareTeamService ipdCareTeamService) {
        this.ipdCareTeamService = ipdCareTeamService;
    }

    @RequestMapping(value = "/participants", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<Object> saveCareTeamParticipants(@RequestBody CareTeamRequest careTeamRequest) {
        if (!Context.isAuthenticated()) {
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"OpenMRS\"");
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User is not authenticated"), responseHeaders, UNAUTHORIZED);
        }
        try {
            if (!Context.getUserContext().hasPrivilege(PrivilegeConstants.EDIT_CARE_TEAM)) {
                return new ResponseEntity<>(RestUtil.wrapErrorResponse(new Exception(), "User doesn't have the following privilege " + PrivilegeConstants.EDIT_CARE_TEAM), FORBIDDEN);
            }
            CareTeam careTeam = ipdCareTeamService.saveCareTeamParticipants(careTeamRequest);
            return new ResponseEntity<>(CareTeamResponse.createFrom(careTeam), OK);
        } catch (Exception e) {
            log.error("Runtime error while trying to save care team participants", e);
            return new ResponseEntity<>(RestUtil.wrapErrorResponse(e, e.getMessage()), BAD_REQUEST);
        }
    }

}
