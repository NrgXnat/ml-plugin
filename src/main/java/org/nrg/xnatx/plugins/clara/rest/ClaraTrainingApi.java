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
import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xapi.rest.XapiRequestMapping;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnatx.plugins.clara.models.TrainingSessionLaunchModel;
import org.nrg.xnatx.plugins.clara.services.ClaraConfigurationService;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Api("Clara Training Management API")
@XapiRestController
@RequestMapping(value = "/clara/train")
@Slf4j
public class ClaraTrainingApi extends AbstractClaraRestController {
    @Autowired
    protected ClaraTrainingApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final ClaraConfigurationService configurations, final ClaraProcessingService processing) {
        super(userManagementService, roleHolder);
        _configurations = configurations;
        _processing = processing;
    }

    @ApiOperation(value = "Get list of training configurations for the specified project.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "List of training configurations successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "configs/{project}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, String> getTrainingConfigurations(final @PathVariable String project) throws NotFoundException {
        return _configurations.retrieveTrainingConfigurations(getSessionUser(), project);
    }

    @ApiOperation(value = "Create training configuration object in specified project using the provided label.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{label}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public ClaraTrainconfig createTrainingConfigurationXml(final @PathVariable String project, final @PathVariable String label, final @RequestBody ClaraTrainconfig configuration) throws ResourceAlreadyExistsException {
        configuration.setProject(project);
        configuration.setLabel(label);
        return _configurations.createTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Create training configuration object in specified project using the provided label.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{label}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public JsonNode createTrainingConfiguration(final @PathVariable String project, final @PathVariable String label, final @RequestBody JsonNode configuration) throws ResourceAlreadyExistsException {
        return _configurations.createTrainingConfiguration(getSessionUser(), project, label, configuration).getJsonConfiguration();
    }

    @ApiOperation(value = "Create training configuration object in specified project using the provided label.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{label}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public JsonNode createTrainingConfiguration(final @PathVariable String project, final @PathVariable String label, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized) throws ResourceAlreadyExistsException {
        return _configurations.createTrainingConfiguration(getSessionUser(), project, label, configuration, parameterized).getJsonConfiguration();
    }

    @ApiOperation(value = "Get project training configuration object.", notes = "This returns the full XML-based ClaraTrainconfig object, which includes the JSON training configuration template, as well as the list of parameterizable values.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration object successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session object."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{configId}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ClaraTrainconfig getTrainingConfiguration(final @PathVariable String configId) throws NotFoundException {
        return _configurations.retrieveTrainingConfiguration(getSessionUser(), configId);
    }

    @ApiOperation(value = "Get project training configuration object.", notes = "This returns the full XML-based ClaraTrainconfig object, which includes the JSON training configuration template, as well as the list of parameterizable values.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration object successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session object."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{idOrLabel}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ClaraTrainconfig getTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return _configurations.retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Get project training configuration template.", notes = "This returns the JSON training configuration template.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "template/{configId}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public JsonNode getTrainingConfigurationTemplate(final @PathVariable String configId) throws NotFoundException {
        return _configurations.retrieveTrainingConfiguration(getSessionUser(), configId).getJsonConfiguration();
    }

    @ApiOperation(value = "Get project training configuration template.", notes = "This returns the JSON training configuration template.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "template/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public JsonNode getTrainingConfigurationTemplate(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return _configurations.retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getJsonConfiguration();
    }

    @ApiOperation(value = "Get project training configuration parameters.", notes = "This returns the list of parameters for which the user can supply values when rendering the JSON training configuration template.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "parameters/{configId}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> getTrainingConfigurationParameters(final @PathVariable String configId) throws NotFoundException {
        return _configurations.retrieveTrainingConfiguration(getSessionUser(), configId).getParameterValues();
    }

    @ApiOperation(value = "Get project training configuration parameters.", notes = "This returns the list of parameters for which the user can supply values when rendering the JSON training configuration template.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "parameters/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> getTrainingConfigurationParameters(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return _configurations.retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getParameterValues();
    }

    @ApiOperation(value = "Renders the project training configuration.", notes = "This returns the training configuration template, substituting the values in the parameter map for the value in the JSON training configuration template at the specified path.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully rendered."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "render/{configId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode renderTrainingConfiguration(final @PathVariable String configId, final @RequestBody(required = false) Map<String, String> parameters) throws NotFoundException {
        return _configurations.renderTrainingConfiguration(getSessionUser(), configId, parameters);
    }

    @ApiOperation(value = "Renders the project training configuration.", notes = "This returns the training configuration template, substituting the values in the parameter map for the value in the JSON training configuration template at the specified path.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "render/{project}/{idOrLabel}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode renderTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody(required = false) Map<String, String> parameters) throws NotFoundException {
        return _configurations.renderTrainingConfiguration(getSessionUser(), project, idOrLabel, parameters);
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{configId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfiguration(final @PathVariable String configId, final @RequestBody JsonNode configuration) throws NotFoundException {
        return _configurations.updateTrainingConfiguration(getSessionUser(), configId, configuration).getJsonConfiguration();
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{idOrLabel}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody JsonNode configuration) throws NotFoundException {
        return _configurations.updateTrainingConfiguration(getSessionUser(), project, idOrLabel, configuration).getJsonConfiguration();
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{configId}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfiguration(final @PathVariable String configId, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized) throws NotFoundException {
        return _configurations.updateTrainingConfiguration(getSessionUser(), configId, configuration, parameterized).getJsonConfiguration();
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{idOrLabel}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized) throws NotFoundException {
        return _configurations.updateTrainingConfiguration(getSessionUser(), project, idOrLabel, configuration, parameterized).getJsonConfiguration();
    }

    @ApiOperation(value = "Update project training configuration parameterizable properties.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "parameters/{configId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfigurationParameters(final @PathVariable String configId, final @RequestBody List<String> parameterized) throws NotFoundException {
        return _configurations.updateTrainingConfigurationParameters(getSessionUser(), configId, parameterized).getJsonConfiguration();
    }

    @ApiOperation(value = "Update project training configuration parameterizable properties.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "parameters/{project}/{idOrLabel}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode updateTrainingConfigurationParameters(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody List<String> parameterized) throws NotFoundException {
        return _configurations.updateTrainingConfigurationParameters(getSessionUser(), project, idOrLabel, parameterized).getJsonConfiguration();
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{configId}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationXml(final @PathVariable String configId, final @RequestBody ClaraTrainconfig configuration) throws NotFoundException, DataFormatException {
        validateExperimentId(configId, configuration);
        return _configurations.updateTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Update project training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{idOrLabel}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationXml(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody ClaraTrainconfig configuration) throws NotFoundException, DataFormatException {
        validateExperimentIdOrLabel(project, idOrLabel, configuration);
        return _configurations.updateTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{configId}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingConfiguration(final @PathVariable String configId) throws NotFoundException {
        _configurations.deleteTrainingConfiguration(getSessionUser(), configId);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "config/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        _configurations.deleteTrainingConfiguration(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Launch training session.", notes = "This call returns the ID of the training session instance. That ID can be used to retrieve the status of the training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully launched."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "launch", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public String launchTraining(final @RequestBody TrainingSessionLaunchModel launchModel) throws NotFoundException, ResourceAlreadyExistsException {
        return _processing.launchTrainingSession(getSessionUser(), launchModel.getLabel(), launchModel.getModelId(), launchModel.getConfigurationId(), launchModel.getCollectionId(), launchModel.getParameters()).getId();
    }

    @ApiOperation(value = "Get training session status.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session status successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "status/{sessionId}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public String getTrainingSessionStatus(final @PathVariable String sessionId) throws NotFoundException {
        return _processing.getSessionStatus(getSessionUser(), sessionId);
    }

    @ApiOperation(value = "Update training session status.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session status successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "status/{sessionId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public String getTrainingSessionStatus(final @PathVariable String sessionId, final @RequestBody String status) throws NotFoundException {
        return _processing.setSessionStatus(getSessionUser(), sessionId, status);
    }

    @ApiOperation(value = "Annotate training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully annotated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "annotate/{sessionId}", produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public String annotateTrainingSession(final @PathVariable String sessionId, final @RequestBody String notes) throws NotFoundException {
        return _processing.annotateSession(getSessionUser(), sessionId, notes);
    }

    private final ClaraConfigurationService _configurations;
    private final ClaraProcessingService    _processing;
}
