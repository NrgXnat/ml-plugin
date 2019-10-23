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
import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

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
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xdat.security.helpers.AccessLevel;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnatx.plugins.clara.services.ClaraModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Api("Clara Model Management API")
@XapiRestController
@RequestMapping(value = "/clara/models")
@Slf4j
public class ClaraModelsApi extends AbstractXapiRestController {
    @Autowired
    protected ClaraModelsApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final ClaraModelService models) {
        super(userManagementService, roleHolder);
        _models = models;
    }

    @ApiOperation(value = "Get list of models in the specified project.", notes = "The return value is a map of model IDs along with the label for the model in the specified project.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "List of models successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{project}", produces = APPLICATION_JSON_VALUE, method = GET, restrictTo = AccessLevel.Read)
    @ResponseBody
    public Map<String, String> getModels(final @PathVariable String project) throws NotFoundException {
        return _models.retrieveClaraModels(getSessionUser(), project);
    }

    @ApiOperation(value = "Create project model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{label}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public ClaraModel createModel(final @PathVariable String project, final @PathVariable String label) {
        return _models.createClaraModel(getSessionUser(), project, label);
    }

    @ApiOperation(value = "Get model with the indicated ID.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{modelId}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ClaraModel getModel(final @PathVariable String modelId) throws NotFoundException {
        return _models.retrieveClaraModel(getSessionUser(), modelId);
    }

    @ApiOperation(value = "Get model with the specified ID in the project.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{idOrLabel}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ClaraModel getModel(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return _models.retrieveClaraModel(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Delete model with the specified ID.")
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{modelId}", method = DELETE)
    public void deleteModel(final @PathVariable String modelId) throws NotFoundException {
        _models.deleteClaraModel(getSessionUser(), modelId);
    }

    @ApiOperation(value = "Delete model with the specified ID in the project.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{idOrLabel}", method = DELETE)
    public void deleteModel(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        _models.deleteClaraModel(getSessionUser(), project, idOrLabel);
    }

    private final ClaraModelService _models;
}
