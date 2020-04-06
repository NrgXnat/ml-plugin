/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.rest.ManageClaraApi
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.rest;

import static lombok.AccessLevel.PROTECTED;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_XML_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;
import static org.springframework.web.bind.annotation.RequestMethod.DELETE;
import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;
import static org.springframework.web.bind.annotation.RequestMethod.PUT;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xapi.rest.XapiRequestMapping;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnatx.plugins.clara.services.ClaraConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Api("Clara Training Configuration Management API")
@XapiRestController
@RequestMapping(value = "/clara/config")
@Getter(PROTECTED)
@Accessors(prefix = "_")
@Slf4j
public class ClaraConfigurationApi extends AbstractClaraRestController {
    @Autowired
    protected ClaraConfigurationApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final ClaraConfigurationService service) {
        super(userManagementService, roleHolder);
        _service = service;
    }

    @ApiOperation(value = "Get list of all training configurations accessible to the current user.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "List of training configurations successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> getAllTrainingConfigurations() {
        return getService().retrieveTrainingConfigurations(getSessionUser());
    }

    @ApiOperation(value = "Get list of training configurations for the specified project.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "List of training configurations successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, String> getTrainingConfigurations(final @PathVariable String project) throws NotFoundException, InsufficientPrivilegesException {
        return getService().retrieveTrainingConfigurations(getSessionUser(), project);
    }

    @ApiOperation(value = "Create training configuration object in specified project using the provided label.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public String createTrainingConfigurationXml(final @RequestBody ClaraTrainconfig configuration) throws ResourceAlreadyExistsException, DataFormatException {
        if (StringUtils.isAnyBlank(configuration.getProject(), configuration.getLabel())) {
            throw new DataFormatException("You must provide a valid value for both project and label to create a new training configuration.");
        }
        return getService().createTrainingConfiguration(getSessionUser(), configuration).getId();
    }

    @ApiOperation(value = "Create training configuration object in specified project.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public String createTrainingConfiguration(final @PathVariable String project, final @RequestBody ClaraTrainconfig configuration) throws ResourceAlreadyExistsException, DataFormatException {
        if (StringUtils.isBlank(configuration.getProject())) {
            configuration.setProject(project);
        } else if (!StringUtils.equals(project, configuration.getProject())) {
            throw new DataFormatException("The project specified in the configuration object (" + configuration.getProject() + ") doesn't match the project specified in the URL (" + project + ").");
        }
        return getService().createTrainingConfiguration(getSessionUser(), configuration).getId();
    }

    @ApiOperation(value = "Create training configuration object in specified project using the provided label.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{label}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public String createTrainingConfiguration(final @PathVariable String project, final @PathVariable String label, final @RequestBody JsonNode configuration) throws ResourceAlreadyExistsException {
        return getService().createTrainingConfiguration(getSessionUser(), project, label, configuration).getId();
    }

    @ApiOperation(value = "Create training configuration object in specified project using the provided label.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{label}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public String createTrainingConfiguration(final @PathVariable String project, final @PathVariable String label, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized) throws ResourceAlreadyExistsException {
        return getService().createTrainingConfiguration(getSessionUser(), project, label, configuration, parameterized).getId();
    }

    @ApiOperation(value = "Get project training configuration object.", notes = "This returns the full XML-based ClaraTrainconfig object, which includes the JSON training configuration template, as well as the list of parameterizable values.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration object successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session object."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ClaraTrainconfig getTrainingConfiguration(final @PathVariable String configId) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), configId);
    }

    @ApiOperation(value = "Get project training configuration template.", notes = "This returns the JSON training configuration template.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}/template", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public JsonNode getTrainingConfigurationTemplate(final @PathVariable String configId) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), configId).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Get project training configuration parameters.", notes = "This returns the list of parameters for which the user can supply values when rendering the JSON training configuration template.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}/parameters", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> getTrainingConfigurationParameters(final @PathVariable String configId) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), configId).getConfiguration().getParameterValues();
    }

    @ApiOperation(value = "Renders the project training configuration.", notes = "This returns the training configuration template, substituting the values in the parameter map for the value in the JSON training configuration template at the specified path.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully rendered."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}/render", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode renderTrainingConfiguration(final @PathVariable String configId, final @RequestBody(required = false) Map<String, String> parameters) throws NotFoundException {
        return getService().renderTrainingConfiguration(getSessionUser(), configId, parameters);
    }

    @ApiOperation(value = "Get project training configuration object.", notes = "This returns the full XML-based ClaraTrainconfig object, which includes the JSON training configuration template, as well as the list of parameterizable values.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration object successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session object."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ClaraTrainconfig getTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Get project training configuration template.", notes = "This returns the JSON training configuration template.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/template", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public JsonNode getTrainingConfigurationTemplate(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Get project training configuration parameters.", notes = "This returns the list of parameters for which the user can supply values when rendering the JSON training configuration template.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/parameters", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> getTrainingConfigurationParameters(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getConfiguration().getParameterValues();
    }

    @ApiOperation(value = "Renders the project training configuration.", notes = "This returns the training configuration template, substituting the values in the parameter map for the value in the JSON training configuration template at the specified path.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/render", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode renderTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody(required = false) Map<String, String> parameters) throws NotFoundException {
        return getService().renderTrainingConfiguration(getSessionUser(), project, idOrLabel, parameters);
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationXml(final @PathVariable String configId, final @RequestBody ClaraTrainconfig configuration) throws NotFoundException, DataFormatException {
        validateExperimentId(configId, configuration);
        return getService().updateTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfiguration(final @PathVariable String configId, final @RequestBody JsonNode configuration) throws NotFoundException {
        return getService().updateTrainingConfiguration(getSessionUser(), configId, configuration).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfiguration(final @PathVariable String configId, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized) throws NotFoundException {
        return getService().updateTrainingConfiguration(getSessionUser(), configId, configuration, parameterized).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Update project training configuration parameterizable properties.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}/parameters", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfigurationParameters(final @PathVariable String configId, final @RequestBody List<String> parameterized) throws NotFoundException {
        return getService().updateTrainingConfigurationParameters(getSessionUser(), configId, parameterized).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationXml(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody ClaraTrainconfig configuration) throws NotFoundException, DataFormatException {
        validateExperimentIdOrLabel(project, idOrLabel, configuration);
        return getService().updateTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody JsonNode configuration) throws NotFoundException {
        return getService().updateTrainingConfiguration(getSessionUser(), project, idOrLabel, configuration).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized) throws NotFoundException {
        return getService().updateTrainingConfiguration(getSessionUser(), project, idOrLabel, configuration, parameterized).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Update project training configuration parameterizable properties.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/parameters", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfigurationParameters(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody List<String> parameterized) throws NotFoundException {
        return getService().updateTrainingConfigurationParameters(getSessionUser(), project, idOrLabel, parameterized).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{configId}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingConfiguration(final @PathVariable String configId) throws NotFoundException {
        getService().deleteTrainingConfiguration(getSessionUser(), configId);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        getService().deleteTrainingConfiguration(getSessionUser(), project, idOrLabel);
    }

    private final ClaraConfigurationService _service;
}
