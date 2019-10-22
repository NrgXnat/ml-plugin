/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.rest.ManageClaraApi
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.rest;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_XML_VALUE;
import static org.springframework.web.bind.annotation.RequestMethod.DELETE;
import static org.springframework.web.bind.annotation.RequestMethod.POST;
import static org.springframework.web.bind.annotation.RequestMethod.PUT;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.rest.AbstractXapiRestController;
import org.nrg.xapi.rest.XapiRequestMapping;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnatx.plugins.clara.services.ClaraManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Api
@XapiRestController
@RequestMapping(value = "/clara/data")
@Slf4j
public class ManageClaraApi extends AbstractXapiRestController {
    @Autowired
    protected ManageClaraApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final ClaraManagementService service) {
        super(userManagementService, roleHolder);
        _service = service;
    }

    @ApiOperation(value = "Get project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/configs/{project}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, String> getTrainingConfigurations(final @PathVariable String project) throws NotFoundException {
        return _service.retrieveTrainingConfigurations(getSessionUser(), project);
    }

    @ApiOperation(value = "Get project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{configId}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonNode getTrainingConfiguration(final @PathVariable String configId) throws NotFoundException {
        return _service.retrieveTrainingConfiguration(getSessionUser(), configId).getJsonConfiguration();
    }

    @ApiOperation(value = "Get project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonNode getTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return _service.retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getJsonConfiguration();
    }

    @ApiOperation(value = "Create project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{project}/{label}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public JsonNode createTrainingConfiguration(final @PathVariable String project, final @PathVariable String label, final @RequestBody JsonNode configuration) {
        return _service.createTrainingConfiguration(getSessionUser(), project, label, configuration).getJsonConfiguration();
    }

    @ApiOperation(value = "Update project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{configId}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfiguration(final @PathVariable String configId, final @RequestBody JsonNode configuration) throws NotFoundException {
        return _service.updateClaraTrainingConfiguration(getSessionUser(), configId, configuration);
    }

    @ApiOperation(value = "Update project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{project}/{idOrLabel}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody JsonNode configuration) throws NotFoundException {
        return _service.updateClaraTrainingConfiguration(getSessionUser(), project, idOrLabel, configuration);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{project}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingConfiguration(final @PathVariable String project) throws NotFoundException {
        _service.deleteTrainingConfiguration(getSessionUser(), project);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        _service.deleteTrainingConfiguration(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Launch training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully launched."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/launch/{project}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public String launchTraining(final @PathVariable String project) throws NotFoundException {
        return _service.launchTrainingSession(getSessionUser(), project);
    }

    @ApiOperation(value = "Launch training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully launched."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/launch/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public String launchTrainingSession(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return _service.launchTrainingSession(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Get training session status.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session status successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/launch/status/{sessionId}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public String getTrainingSessionStatus(final @PathVariable String sessionId) throws NotFoundException {
        return _service.getTrainingSessionStatus(getSessionUser(), sessionId);
    }

    private final ClaraManagementService _service;
}
