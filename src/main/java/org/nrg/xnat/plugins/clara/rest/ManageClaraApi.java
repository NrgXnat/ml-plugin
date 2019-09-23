/*
 * xnat-template: org.nrg.xnat.plugins.template.rest.TemplateApi
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.plugins.clara.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.xapi.rest.AbstractXapiRestController;
import org.nrg.xapi.rest.XapiRequestMapping;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnat.plugins.clara.services.ClaraManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_XML_VALUE;
import static org.springframework.web.bind.annotation.RequestMethod.*;

@Api
@XapiRestController
@RequestMapping(value = "/clara")
@Slf4j
public class ManageClaraApi extends AbstractXapiRestController {
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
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
    @XapiRequestMapping(value = "train/config/{projectId}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public ClaraTrainconfig getTrainingConfiguration(final @PathVariable String projectId) {
        return _service.retrieveClaraTrainingConfiguration(getSessionUser(), projectId);
    }

    @ApiOperation(value = "Get project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{projectId}/{type}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public ClaraTrainconfig getTrainingConfiguration(final @PathVariable String projectId, final @PathVariable String type) {
        return _service.retrieveClaraTrainingConfiguration(getSessionUser(), projectId, type);
    }

    @ApiOperation(value = "Create project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public ClaraTrainconfig createTrainingConfiguration(final @RequestBody ClaraTrainconfig configuration) {
        return _service.createClaraTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Update project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfiguration(final @RequestBody ClaraTrainconfig configuration) {
        return _service.updateClaraTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{projectId}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingConfiguration(final @PathVariable String projectId) {
        _service.deleteClaraTrainingConfiguration(getSessionUser(), projectId);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/config/{projectId}/{type}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void updateTrainingConfiguration(final @PathVariable String projectId, final @PathVariable String type) {
        _service.deleteClaraTrainingConfiguration(getSessionUser(), projectId, type);
    }

    @ApiOperation(value = "Launch training run.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training run successfully launched."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/launch/{projectId}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public String launchTraining(final @PathVariable String projectId) {
        return _service.launchClaraTrainingRun(getSessionUser(), projectId);
    }

    @ApiOperation(value = "Launch training run.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training run successfully launched."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/launch/{projectId}/{type}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public String launchTrainingRun(final @PathVariable String projectId, final @PathVariable String type) {
        return _service.launchClaraTrainingRun(getSessionUser(), projectId, type);
    }

    @ApiOperation(value = "Get training run status.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training run status successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "train/launch/status/{runId}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public String getTrainingRunStatus(final @PathVariable String runId) {
        return _service.getClaraTrainingRunStatus(getSessionUser(), runId);
    }

    private final ClaraManagementService _service;
}
