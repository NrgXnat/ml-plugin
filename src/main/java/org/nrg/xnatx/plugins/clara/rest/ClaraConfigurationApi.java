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
import org.jetbrains.annotations.NotNull;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xapi.rest.XapiRequestMapping;
import org.nrg.xdat.model.ClaraParameterizedconfigI;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnatx.plugins.clara.services.ClaraConfigurationService;
import org.nrg.xnatx.plugins.collection.services.DatasetCollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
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
    protected ClaraConfigurationApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final NamedParameterJdbcTemplate template, final ClaraConfigurationService service, final DatasetCollectionService collections) {
        super(userManagementService, roleHolder, template);
        _service = service;
        _collections = collections;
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

    @ApiOperation(value = "Create new training configuration object and return the ID of the newly created object.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = POST)
    @ResponseBody
    public ClaraTrainconfig createTrainingConfiguration(final @RequestBody ClaraTrainconfig configuration) throws ResourceAlreadyExistsException, DataFormatException {
        if (StringUtils.isAnyBlank(configuration.getProject(), configuration.getLabel())) {
            throw new DataFormatException("You must provide a valid value for both project and label to create a new training configuration.");
        }
        return getService().createTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Create new training configuration object and return the ID of the newly created object.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{label}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = POST)
    @ResponseBody
    public ClaraTrainconfig createTrainingConfiguration(final @PathVariable String project, final @PathVariable String label, final @RequestBody ClaraTrainconfig configuration) throws ResourceAlreadyExistsException, DataFormatException {
        configuration.setProject(project);
        configuration.setLabel(label);
        return getService().createTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Create new training configuration object and return the ID of the newly created object.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 409, message = "A training configuration with the same label already exists in the specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{label}", consumes = MULTIPART_FORM_DATA_VALUE, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = POST)
    @ResponseBody
    public ClaraTrainconfig createTrainingConfiguration(final @PathVariable String project, final @PathVariable String label, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterizable, final @RequestParam(required = false) JsonNode dataset) throws ResourceAlreadyExistsException, NotFoundException, DataFormatException {
        final ClaraTrainconfig config = getClaraTrainconfigWithProperties(null, project, label, configuration, parameterizable, dataset);
        return getService().createTrainingConfiguration(getSessionUser(), config);
    }

    @ApiOperation(value = "Get project training configuration object.", notes = "This returns the full XML-based ClaraTrainconfig object, which includes the JSON training configuration template, as well as the list of parameterizable values.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration object successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration object."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}", produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = GET)
    @ResponseBody
    public ClaraTrainconfig retrieveTrainingConfiguration(final @PathVariable String id) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), id);
    }

    @ApiOperation(value = "Get project training configuration object.", notes = "This returns the full XML-based ClaraTrainconfig object, which includes the JSON training configuration template, as well as the list of parameterizable values.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration object successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration object."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = GET)
    @ResponseBody
    public ClaraTrainconfig retrieveTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Get project training configuration template.", notes = "This returns the JSON training configuration template.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/template", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public JsonNode retrieveTrainingConfigurationTemplate(final @PathVariable String id) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), id).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Get project training configuration template.", notes = "This returns the JSON training configuration template.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/template", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public JsonNode retrieveTrainingConfigurationTemplate(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getConfiguration().getJsonTemplate();
    }

    @ApiOperation(value = "Get project training configuration parameters.", notes = "This returns the list of parameters for which the user can supply values when rendering the JSON training configuration template.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/parameters", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> retrieveTrainingConfigurationParameters(final @PathVariable String id) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), id).getConfiguration().getParameterValues();
    }

    @ApiOperation(value = "Get project training configuration parameters.", notes = "This returns the list of parameters for which the user can supply values when rendering the JSON training configuration template.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/parameters", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> retrieveTrainingConfigurationParameters(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getConfiguration().getParameterValues();
    }

    @ApiOperation(value = "Get training configuration dataset template.", notes = "This returns the JSON training configuration dataset template.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration dataset template successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/dataset/template", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public JsonNode retrieveTrainingConfigurationDatasetTemplate(final @PathVariable String id) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), id).getDataset().getJsonTemplate();
    }

    @ApiOperation(value = "Get training configuration dataset template.", notes = "This returns the JSON training configuration dataset template.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration dataset template successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/dataset/template", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public JsonNode retrieveTrainingConfigurationDatasetTemplate(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getDataset().getJsonTemplate();
    }

    @ApiOperation(value = "Get training configuration dataset parameters.", notes = "This returns the list of parameters for which the user can supply values when rendering the JSON training configuration dataset template.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration dataset parameters successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/dataset/parameters", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> retrieveTrainingConfigurationDatasetParameters(final @PathVariable String id) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), id).getDataset().getParameterValues();
    }

    @ApiOperation(value = "Get training configuration dataset parameters.", notes = "This returns the list of parameters for which the user can supply values when rendering the JSON training configuration dataset template.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration dataset parameters successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/dataset/parameters", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> retrieveTrainingConfigurationDatasetParameters(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel).getDataset().getParameterValues();
    }

    @ApiOperation(value = "Update training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfiguration(final @PathVariable String id, final @RequestBody ClaraTrainconfig configuration) throws NotFoundException, DataFormatException {
        validateExperiment(id, configuration);
        return getService().updateTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Update project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody ClaraTrainconfig configuration) throws NotFoundException, DataFormatException {
        validateExperiment(project, idOrLabel, configuration);
        return getService().updateTrainingConfiguration(getSessionUser(), configuration);
    }

    @ApiOperation(value = "Update project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}", consumes = MULTIPART_FORM_DATA_VALUE, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfiguration(final @PathVariable String id, final @RequestParam(required = false) String label, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized, final @RequestParam(required = false) JsonNode dataset) throws NotFoundException, DataFormatException {
        validateExperiment(id, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        final ClaraTrainconfig trainConfig = getClaraTrainconfigWithProperties(id, null, label, configuration, parameterized, dataset);
        return getService().updateTrainingConfiguration(getSessionUser(), trainConfig);
    }

    @ApiOperation(value = "Update project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "projects/{project}/{idOrLabel}", consumes = MULTIPART_FORM_DATA_VALUE, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestParam(required = false) String label, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized, final @RequestParam(required = false) JsonNode dataset) throws NotFoundException, DataFormatException {
        validateExperiment(project, idOrLabel, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        final ClaraTrainconfig trainConfig = getClaraTrainconfigWithProperties(idOrLabel, project, label, configuration, parameterized, dataset);
        return getService().updateTrainingConfiguration(getSessionUser(), trainConfig);
    }

    @ApiOperation(value = "Update project training configuration.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", consumes = MULTIPART_FORM_DATA_VALUE, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestParam JsonNode configuration, final @RequestParam(required = false) List<String> parameterized) throws NotFoundException, DataFormatException {
        validateExperiment(project, idOrLabel, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return getService().updateTrainingConfiguration(getSessionUser(), project, idOrLabel, configuration, parameterized);
    }

    @ApiOperation(value = "Update project training configuration parameterizable properties.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/parameters", consumes = APPLICATION_JSON_VALUE, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationParameters(final @PathVariable String id, final @RequestBody List<String> parameterized) throws NotFoundException, DataFormatException {
        validateExperiment(id, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return getService().updateTrainingConfigurationParameters(getSessionUser(), id, parameterized);
    }

    @ApiOperation(value = "Update project training configuration parameterizable properties.", response = ClaraTrainconfig.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration parameters successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/parameters", consumes = APPLICATION_JSON_VALUE, produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationParameters(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody List<String> parameterized) throws NotFoundException, DataFormatException {
        validateExperiment(project, idOrLabel, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return getService().updateTrainingConfigurationParameters(getSessionUser(), project, idOrLabel, parameterized);
    }

    @ApiOperation(value = "Update project training configuration dataset template.", notes = "This returns the updated JSON training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration dataset template successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/dataset/template", produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationDatasetTemplate(final @PathVariable String id, final @RequestBody JsonNode template) throws NotFoundException, DataFormatException {
        validateExperiment(id, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return updateDatasetTemplate(getService().retrieveTrainingConfiguration(getSessionUser(), id), template);
    }

    @ApiOperation(value = "Update project training configuration dataset template.", notes = "This returns the updated JSON training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration dataset template successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/dataset/template", produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationDatasetTemplate(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody JsonNode template) throws NotFoundException, DataFormatException {
        validateExperiment(project, idOrLabel, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return updateDatasetTemplate(getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel), template);
    }

    @ApiOperation(value = "Update project training configuration dataset template.", notes = "This returns the updated JSON training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration dataset template successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/dataset/parameters", produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationDatasetParameters(final @PathVariable String id, final @RequestBody JsonNode parameterizable) throws NotFoundException, DataFormatException {
        validateExperiment(id, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return updateDatasetParameters(getService().retrieveTrainingConfiguration(getSessionUser(), id), parameterizable);
    }

    @ApiOperation(value = "Update project training configuration dataset template.", notes = "This returns the updated JSON training configuration.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration dataset template successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/dataset/parameters", produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainconfig updateTrainingConfigurationDatasetParameters(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody JsonNode parameterizable) throws NotFoundException, DataFormatException {
        validateExperiment(project, idOrLabel, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return updateDatasetParameters(getService().retrieveTrainingConfiguration(getSessionUser(), project, idOrLabel), parameterizable);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingConfiguration(final @PathVariable String id) throws NotFoundException {
        getService().deleteTrainingConfiguration(getSessionUser(), id);
    }

    @ApiOperation(value = "Delete project training configuration.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        getService().deleteTrainingConfiguration(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Renders the project training configuration.", notes = "This returns the training configuration template, substituting the values in the parameter map for the value in the JSON training configuration template at the specified path.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully rendered."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/render", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode renderTrainingConfiguration(final @PathVariable String id, final @RequestBody(required = false) Map<String, String> parameters) throws NotFoundException {
        validateExperiment(id, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return getService().renderTrainingConfiguration(getSessionUser(), id, parameters);
    }

    @ApiOperation(value = "Renders the project training configuration.", notes = "This returns the training configuration template, substituting the values in the parameter map for the value in the JSON training configuration template at the specified path.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/render", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode renderTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody(required = false) Map<String, String> parameters) throws NotFoundException {
        validateExperiment(project, idOrLabel, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return getService().renderTrainingConfiguration(getSessionUser(), project, idOrLabel, parameters);
    }

    @ApiOperation(value = "Renders the project training configuration.", notes = "This returns the training configuration template, substituting the values in the parameter map for the value in the JSON training configuration template at the specified path.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully rendered."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{id}/render/{collectionId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode renderFullTrainingConfiguration(final @PathVariable String id, final @PathVariable String collectionId, final @RequestBody(required = false) Map<String, String> parameters) throws NotFoundException {
        validateExperiment(id, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        return getService().renderTrainingConfiguration(getSessionUser(), retrieveTrainingConfiguration(id), getCollections().findById(getSessionUser(), collectionId), parameters);
    }

    @ApiOperation(value = "Renders the project training configuration.", notes = "This returns the training configuration template, substituting the values in the parameter map for the value in the JSON training configuration template at the specified path.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training configuration successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training configuration."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/render/{collectionId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public JsonNode renderFullTrainingConfiguration(final @PathVariable String project, final @PathVariable String idOrLabel, final @PathVariable String collectionId, final @RequestBody(required = false) Map<String, String> parameters) throws NotFoundException {
        return getService().renderTrainingConfiguration(getSessionUser(), validateExperiment(project, idOrLabel, ClaraTrainconfig.SCHEMA_ELEMENT_NAME), collectionId, parameters);
    }

    private ClaraTrainconfig updateDatasetTemplate(final ClaraTrainconfig config, final JsonNode template) throws NotFoundException, DataFormatException {
        config.getDataset().setJsonTemplate(template);
        getService().updateTrainingConfiguration(getSessionUser(), config);
        return config;
    }

    private ClaraTrainconfig updateDatasetParameters(final ClaraTrainconfig config, final JsonNode parameterizable) throws NotFoundException, DataFormatException {
        config.getDataset().setJsonParameterizable(parameterizable);
        getService().updateTrainingConfiguration(getSessionUser(), config);
        return config;
    }

    @NotNull
    private ClaraTrainconfig getClaraTrainconfigWithProperties(final String id, final String project, final String label, final JsonNode configuration, final List<String> parameterizable, final JsonNode dataset) throws NotFoundException, DataFormatException {
        final boolean          hasId      = StringUtils.isNotBlank(id);
        final boolean          hasProject = StringUtils.isNotBlank(project);
        final boolean          hasLabel   = StringUtils.isNotBlank(label);
        final ClaraTrainconfig config     = hasId ? new ClaraTrainconfig() : (hasProject ? (hasLabel ? _service.retrieveTrainingConfiguration(getSessionUser(), project, label) : _service.retrieveTrainingConfiguration(getSessionUser(), project, id)) : _service.retrieveTrainingConfiguration(getSessionUser(), id));
        if (hasProject) {
            if (StringUtils.isBlank(config.getProject())) {
                config.setProject(project);
            } else if (!StringUtils.equals(project, config.getProject())) {
                throw new DataFormatException("You can't change the project for an existing training configuration");
            }
        }
        if (hasLabel && !StringUtils.equals(label, config.getLabel())) {
            config.setLabel(label);
        }
        if (configuration != null) {
            config.setConfiguration(configuration.asText(), parameterizable);
        }
        if (dataset != null) {
            final ClaraParameterizedconfig datasetConfig = new ClaraParameterizedconfig();
            datasetConfig.setFromJson(dataset);
            try {
                config.setDataset((ClaraParameterizedconfigI) datasetConfig);
            } catch (Exception e) {
                log.error("An error occurred trying to set the dataset configuration.");
            }
        }
        return config;
    }

    private final ClaraConfigurationService _service;
    private final DatasetCollectionService  _collections;
}
