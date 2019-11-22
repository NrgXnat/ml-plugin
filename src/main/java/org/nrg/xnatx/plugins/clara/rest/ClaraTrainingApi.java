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
import static org.springframework.web.bind.annotation.RequestMethod.DELETE;
import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;
import static org.springframework.web.bind.annotation.RequestMethod.PUT;
import org.nrg.xdat.om.ClaraModel;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.net.URI;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.io.xnat.XnatCatalogURIIterator;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xapi.rest.XapiRequestMapping;
import org.nrg.xdat.model.XnatAbstractresourceI;
import org.nrg.xdat.om.ClaraTrainsession;
import org.nrg.xdat.om.XnatResourcecatalog;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.models.DataSetModel;
import org.nrg.xnatx.plugins.clara.models.LaunchTrainingRequestData;
import org.nrg.xnatx.plugins.clara.services.ClaraModelService;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.InputStreamSource;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.xml.sax.SAXException;

@Api("Clara Training Management API")
@XapiRestController
@RequestMapping(value = "/clara/train")
@Getter(PROTECTED)
@Accessors(prefix = "_")
@Slf4j
public class ClaraTrainingApi extends AbstractClaraRestController {
    @Autowired
    protected ClaraTrainingApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final ClaraProcessingService service, final ClaraModelService models) {
        super(userManagementService, roleHolder);
        _service = service;
        _models = models;
    }

    @ApiOperation(value = "Get list of all training sessions accessible to the current user.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "List of training sessions successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> getAllTrainingSessions() {
        return getService().retrieveTrainingSessions(getSessionUser());
    }

    @ApiOperation(value = "Get list of training sessions for the specified project.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "List of training sessions successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, String>> getTrainingSessions(final @PathVariable String project) throws NotFoundException, InsufficientPrivilegesException {
        return getService().retrieveTrainingSessions(getSessionUser(), project);
    }

    @ApiOperation(value = "Get map of training sessions organized by status for the specified project.", notes = "The value for status can include multiple statuses separated by commas, e.g. \".../status/failed,successful\".", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "List of training sessions successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find specified project."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/status/{statuses}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public Map<String, Map<String, Map<String, String>>> getTrainingSessions(final @PathVariable String project, final @PathVariable String statuses) throws NotFoundException, InsufficientPrivilegesException {
        return getService().findSessionsByStatus(getSessionUser(), project, StringUtils.split(statuses, ","));
    }

    @ApiOperation(value = "Launch training session.", notes = "This call returns the ID of the training session instance. That ID can be used to retrieve the status of the training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully launched."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "launch", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = POST)
    @ResponseBody
    public String launchTraining(final @RequestBody LaunchTrainingRequestData launchModel) throws NotFoundException, ResourceAlreadyExistsException {
        return getService().launchTrainingSession(getSessionUser(), launchModel).getId();
    }

    @ApiOperation(value = "Render collection in Clara dataset format.", notes = "This call returns the collection with the submitted ID, formatted as a Clara dataset JSON file.", response = DataSetModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Dataset retrieved and rendered."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced data collection."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "dataset/{collectionId}", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public DataSetModel renderDataSet(final @PathVariable long collectionId) throws NotFoundException {
        try {
            return getService().renderDataSet(getSessionUser(), collectionId);
        } catch (InsufficientPrivilegesException e) {
            log.warn("User {} tried to render collection with ID {} in project {}, but doesn't have read permissions on that project.", e.getUsername(), e.getResource(), e.getProject());
            throw new NotFoundException("No collection with ID " + collectionId + " found.");
        }
    }

    @ApiOperation(value = "Queue an existing training session for execution.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully queued."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}/queue", produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public ClaraTrainsession queueTraining(final @PathVariable String sessionId) throws NotFoundException {
        return getService().queueTrainingSession(getSessionUser(), sessionId);
    }

    @ApiOperation(value = "Queue an existing training session for execution.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully queued."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/queue", produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public ClaraTrainsession queueTraining(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().queueTrainingSession(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Get training session status.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session status successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}/status", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public String getTrainingSessionStatus(final @PathVariable String sessionId) throws NotFoundException {
        return getService().getSessionStatus(getSessionUser(), sessionId);
    }

    @ApiOperation(value = "Update training session status.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session status successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}/status", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public String setTrainingSessionStatus(final @PathVariable String sessionId, final @RequestBody String status) throws NotFoundException {
        return getService().setSessionStatus(getSessionUser(), sessionId, status);
    }

    @ApiOperation(value = "Annotate training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully annotated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}/annotate", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public String getTrainingSessionAnnotation(final @PathVariable String sessionId) throws NotFoundException {
        return getService().getSessionAnnotation(getSessionUser(), sessionId);
    }

    @ApiOperation(value = "Annotate training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully annotated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}/annotate", produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public String annotateTrainingSession(final @PathVariable String sessionId, final @RequestBody String notes) throws NotFoundException {
        return getService().annotateSession(getSessionUser(), sessionId, notes);
    }

    @ApiOperation(value = "Get training session status.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session status successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/status", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public String getTrainingSessionStatus(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().getSessionStatus(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Update training session status.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session status successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/status", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public String setTrainingSessionStatus(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody String status) throws NotFoundException {
        return getService().setSessionStatus(getSessionUser(), project, idOrLabel, status);
    }

    @ApiOperation(value = "Annotate training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully annotated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/annotate", produces = APPLICATION_JSON_VALUE, method = GET)
    @ResponseBody
    public String getTrainingSessionAnnotation(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().getSessionAnnotation(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Annotate training session.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully annotated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}/annotate", produces = APPLICATION_JSON_VALUE, method = PUT)
    @ResponseBody
    public String annotateTrainingSession(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody String notes) throws NotFoundException {
        return getService().annotateSession(getSessionUser(), project, idOrLabel, notes);
    }

    @ApiOperation(value = "Get training session.", notes = "This returns the full XML-based ClaraTrainsession object, which includes references to the input objects (i.e. training configuration, data collection, model), as well as the list of parameters provided for this session.", response = ClaraTrainsession.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ClaraTrainsession getTrainingSession(final @PathVariable String sessionId) throws NotFoundException {
        return getService().retrieveTrainingSession(getSessionUser(), sessionId);
    }

    @ApiOperation(value = "Get training session.", notes = "This returns the full XML-based ClaraTrainsession object, which includes references to the input objects (i.e. training configuration, data collection, model), as well as the list of parameters provided for this session.", response = ClaraTrainsession.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ClaraTrainsession getTrainingSession(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getService().retrieveTrainingSession(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Update training session.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainsession updateTrainingSession(final @PathVariable String sessionId, final @RequestBody ClaraTrainsession session) throws DataFormatException {
        validateExperimentId(sessionId, session);
        return getService().updateTrainingSession(getSessionUser(), session);
    }

    @ApiOperation(value = "Update training session.", response = JsonNode.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraTrainsession updateTrainingSession(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody ClaraTrainsession session) throws DataFormatException {
        validateExperimentIdOrLabel(project, idOrLabel, session);
        return getService().updateTrainingSession(getSessionUser(), session);
    }

    @ApiOperation(value = "Delete training session.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingSession(final @PathVariable String sessionId) throws NotFoundException {
        getService().deleteTrainingSession(getSessionUser(), sessionId);
    }

    @ApiOperation(value = "Delete training session.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training session successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "project/{project}/{idOrLabel}", produces = APPLICATION_JSON_VALUE, method = DELETE)
    public void deleteTrainingSession(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        getService().deleteTrainingSession(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Create a new model from an existing training session.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully created."),
            @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
            @ApiResponse(code = 403, message = "Not authorized to access this function."),
            @ApiResponse(code = 404, message = "Couldn't find referenced training session."),
            @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{sessionId}/createModel/{project}/{label}", method = POST)
    @ResponseBody
    public String createModel(final @PathVariable String sessionId, final @PathVariable String project, final @PathVariable String label,
                              @ApiParam("Indicates whether the best model should be used if it is different than the final model") @RequestParam(name = "useBestModel", required = false, defaultValue = "false") final boolean useBestModel) throws Exception {
        ClaraTrainsession existingSession = getService().retrieveTrainingSession(getSessionUser(), sessionId);
        final Map<String, InputStreamSource> sources = new HashMap<>();
        List<XnatAbstractresourceI> results = existingSession.getSessionResults();

        ArrayList<String> urisToCopy = new ArrayList<>();
        String resultsUri = ((XnatResourcecatalog)results.get(1)).getUri();
        File resultsFile = new File(resultsUri);

        if(useBestModel){
            XnatCatalogURIIterator resultFilesIterator = new XnatCatalogURIIterator(resultsFile);
            while (resultFilesIterator.hasNext()) {
                URI nextUri = (URI) resultFilesIterator.next();
                String filename = getLastBitFromUri(nextUri.getPath());

                if (filename.startsWith("model.ckpt")) {
                    urisToCopy.add(filename);
                }
            }
        }
        if(urisToCopy.isEmpty()) {
            //Use final model files unless user requested to use the best model and best model files exist
            XnatCatalogURIIterator resultFilesIterator = new XnatCatalogURIIterator(resultsFile);
            while (resultFilesIterator.hasNext()) {
                URI nextUri = (URI) resultFilesIterator.next();
                String filename = getLastBitFromUri(nextUri.getPath());

                if (filename.startsWith("model_final.ckpt")) {
                    urisToCopy.add(filename);
                }
            }
        }
        String catalogFilename = getLastBitFromUri(resultsUri);
        String catalogDirectory = resultsUri.substring(0,resultsUri.length()-catalogFilename.length());
        for(String filename:urisToCopy) {
            String stringPathToCopy = Paths.get(catalogDirectory, filename).toString();
            File fileToCopy = new File(stringPathToCopy);
            //Remove the _final in the filenames if it exists
            String newFilename = filename.replace("model_final", "model");
            sources.put(newFilename, new InputStreamResource(new FileInputStream(fileToCopy)));
        }

        ClaraModel newClaraModel = _models.createClaraModel(getSessionUser(), project, label, sources);

        return newClaraModel.getId();
    }

    private static String getLastBitFromUri(final String url) {
        return url.replaceFirst(".*/([^/?]+).*", "$1");
    }

    private final ClaraProcessingService _service;
    private final ClaraModelService      _models;
}
