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
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnatx.plugins.clara.services.ClaraModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Api
@XapiRestController
@RequestMapping(value = "/clara/data/train")
@Slf4j
public class ManageClaraModelsApi extends AbstractXapiRestController {
    @Autowired
    protected ManageClaraModelsApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final ClaraModelService models) {
        super(userManagementService, roleHolder);
        _models = models;
    }

    @ApiOperation(value = "Get project model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "configs/{project}", produces = APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, String> getModels(final @PathVariable String project) throws NotFoundException {
        return _models.retrieveClaraModels(getSessionUser(), project);
    }

    @ApiOperation(value = "Get project model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{configId}", produces = APPLICATION_XML_VALUE)
    @ResponseBody
    public ClaraModel getModel(final @PathVariable String configId) throws NotFoundException {
        return _models.retrieveClaraModel(getSessionUser(), configId);
    }

    @ApiOperation(value = "Get project model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{idOrLabel}", produces = APPLICATION_XML_VALUE)
    @ResponseBody
    public ClaraModel getModel(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return _models.retrieveClaraModel(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Create project model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{label}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public ClaraModel createModel(final @PathVariable String project, final @PathVariable String label) {
        return _models.createClaraModel(getSessionUser(), project, label);
    }

    @ApiOperation(value = "Delete project model.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteModel(final @PathVariable String project) throws NotFoundException {
        _models.deleteClaraModel(getSessionUser(), project);
    }

    @ApiOperation(value = "Delete project model.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void updateModel(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        _models.deleteClaraModel(getSessionUser(), project, idOrLabel);
    }

    private final ClaraModelService _models;
}
