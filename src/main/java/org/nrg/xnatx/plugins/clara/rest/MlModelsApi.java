/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.rest.MlModelsApi
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.rest;

import static java.util.stream.Collectors.toMap;
import static lombok.AccessLevel.PROTECTED;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_XML_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;
import static org.springframework.web.bind.annotation.RequestMethod.DELETE;
import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;
import static org.springframework.web.bind.annotation.RequestMethod.PUT;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import java.io.File;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.nrg.action.ServerException;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.rest.XapiRequestMapping;
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xdat.om.XnatResourcecatalog;
import org.nrg.xdat.preferences.SiteConfigPreferences;
import org.nrg.xdat.security.helpers.AccessLevel;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnat.utils.CatalogUtils;
import org.nrg.xnat.web.http.AbstractZipStreamingResponseBody;
import org.nrg.xnat.web.http.CatalogZipStreamingResponseBody;
import org.nrg.xnatx.plugins.clara.services.ClaraModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Api(description = "Machine Learning Model API")
@XapiRestController
@RequestMapping(value = "/ml/models")
@Getter(PROTECTED)
@Accessors(prefix = "_")
@Slf4j
public class MlModelsApi extends AbstractMlRestController {
    @Autowired
    protected MlModelsApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final NamedParameterJdbcTemplate template, final SiteConfigPreferences preferences, final ClaraModelService service) {
        super(userManagementService, roleHolder, template);
        _archivePath = preferences.getArchivePath();
        _service = service;
    }

    @ApiOperation(value = "Get list of models in the specified project.", notes = "The return value is a map of model IDs along with the label for the model in the specified project.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "List of models successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "{project}", produces = APPLICATION_JSON_VALUE, method = GET, restrictTo = AccessLevel.Read)
    @ResponseBody
    public Map<String, String> getModels(final @PathVariable String project) throws NotFoundException, InsufficientPrivilegesException {
        return getService().retrieveClaraModels(getSessionUser(), project);
    }

    @ApiOperation(value = "Create project model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{label}", produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public String createModel(final @PathVariable String project, final @PathVariable String label) {
        return getService().createClaraModel(getSessionUser(), project, label).getId();
    }

    @ApiOperation(value = "Create project model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{label}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public String createModel(final @PathVariable String project, final @PathVariable String label, final @RequestParam("modelFile") MultipartFile[] modelFile) {
        return getService().createClaraModel(getSessionUser(), project, label, getSourcesForMultipartFiles(modelFile)).getId();
    }

    @ApiOperation(value = "Create project model with resources from uploaded zip file.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully created."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{label}", consumes = "application/zip", produces = APPLICATION_XML_VALUE, method = POST)
    @ResponseBody
    public String createModel(final @PathVariable String project, final @PathVariable String label, @RequestBody final Map<String, File> modelFiles) {
        return getService().createClaraModel(getSessionUser(), project, label, getModelFileResourceMap(modelFiles)).getId();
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
        return getService().retrieveClaraModel(getSessionUser(), modelId);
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
        return getService().retrieveClaraModel(getSessionUser(), project, idOrLabel);
    }

    @ApiOperation(value = "Get data for the model with the indicated ID.", response = StreamingResponseBody.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "data/{modelId}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ResponseEntity<StreamingResponseBody> getModelData(final @PathVariable String modelId) throws NotFoundException {
        final ClaraModel model = getService().retrieveClaraModel(getSessionUser(), modelId);
        return getStreamingModelData(model);
    }

    @ApiOperation(value = "Get data for the model with the specified ID in the project.", response = StreamingResponseBody.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully retrieved."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "data/{project}/{idOrLabel}", produces = APPLICATION_XML_VALUE, method = GET)
    @ResponseBody
    public ResponseEntity<StreamingResponseBody> getModelData(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        return getStreamingModelData(getService().retrieveClaraModel(getSessionUser(), project, idOrLabel));
    }

    @ApiOperation(value = "Update model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{modelId}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraModel updateModel(final @PathVariable String modelId, final @RequestBody ClaraModel model) throws DataFormatException, NotFoundException {
        validateExperiment(modelId, model);
        return getService().updateClaraModel(getSessionUser(), model);
    }

    @ApiOperation(value = "Update model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{idOrLabel}", consumes = APPLICATION_XML_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraModel updateModel(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestBody ClaraModel model) throws DataFormatException, NotFoundException {
        validateExperiment(project, idOrLabel, model);
        return getService().updateClaraModel(getSessionUser(), model);
    }

    @ApiOperation(value = "Update data for the specified model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{modelId}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraModel updateModel(final @PathVariable String modelId, final @RequestParam("modelFile") MultipartFile[] modelFile) throws NotFoundException {
        validateExperiment(modelId, ClaraModel.SCHEMA_ELEMENT_NAME);
        return getService().updateClaraModel(getSessionUser(), modelId, getSourcesForMultipartFiles(modelFile));
    }

    @ApiOperation(value = "Update data for the specified model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{modelId}", consumes = "application/zip", produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraModel updateModel(final @PathVariable String modelId, @RequestBody final Map<String, File> modelFiles) throws NotFoundException {
        validateExperiment(modelId, ClaraModel.SCHEMA_ELEMENT_NAME);
        return getService().updateClaraModel(getSessionUser(), modelId, getModelFileResourceMap(modelFiles));
    }

    @ApiOperation(value = "Update data for the specified model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{idOrLabel}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraModel updateModel(final @PathVariable String project, final @PathVariable String idOrLabel, final @RequestParam("modelFile") MultipartFile[] modelFile) throws NotFoundException {
        validateExperiment(project, idOrLabel, ClaraModel.SCHEMA_ELEMENT_NAME);
        return getService().updateClaraModel(getSessionUser(), project, idOrLabel, getSourcesForMultipartFiles(modelFile));
    }

    @ApiOperation(value = "Update data for the specified model.", response = ClaraModel.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully updated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{idOrLabel}", consumes = "application/zip", produces = APPLICATION_XML_VALUE, method = PUT)
    @ResponseBody
    public ClaraModel updateModel(final @PathVariable String project, final @PathVariable String idOrLabel, @RequestBody final Map<String, File> modelFiles) throws NotFoundException {
        validateExperiment(project, idOrLabel, ClaraModel.SCHEMA_ELEMENT_NAME);
        return getService().updateClaraModel(getSessionUser(), project, idOrLabel, getModelFileResourceMap(modelFiles));
    }

    @ApiOperation(value = "Delete model with the specified ID.")
    @ApiResponses({@ApiResponse(code = 200, message = "Model successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{modelId}", method = DELETE)
    public void deleteModel(final @PathVariable String modelId) throws NotFoundException {
        getService().deleteClaraModel(getSessionUser(), modelId);
    }

    @ApiOperation(value = "Delete model with the specified ID in the project.")
    @ApiResponses({@ApiResponse(code = 200, message = "Training model successfully deleted."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 403, message = "Not authorized to access this function."),
                   @ApiResponse(code = 404, message = "Couldn't find referenced model."),
                   @ApiResponse(code = 500, message = "Unexpected error")})
    @XapiRequestMapping(value = "model/{project}/{idOrLabel}", method = DELETE)
    public void deleteModel(final @PathVariable String project, final @PathVariable String idOrLabel) throws NotFoundException {
        getService().deleteClaraModel(getSessionUser(), project, idOrLabel);
    }

    @Nonnull
    private Map<String, FileSystemResource> getModelFileResourceMap(@RequestBody final Map<String, File> modelFiles) {
        return modelFiles.keySet().stream().collect(toMap(Function.identity(), name -> new FileSystemResource(modelFiles.get(name))));
    }

    private Map<String, ? extends InputStreamSource> getSourcesForMultipartFiles(final MultipartFile... files) {
        return Arrays.stream(files).collect(Collectors.toMap(MultipartFile::getOriginalFilename, Function.identity()));
    }

    private ResponseEntity<StreamingResponseBody> getStreamingModelData(final ClaraModel model) throws NotFoundException {
        final XnatResourcecatalog resourceCatalog = model.getModelResource(getSessionUser());
        if (resourceCatalog == null) {
            throw new NotFoundException("Didn't find any resources for model \"" + model.getLabel() + "\" in project " + model.getProject());
        }
        try {
            final CatalogUtils.CatalogData catalog = CatalogUtils.CatalogData.getOrCreate(_archivePath, resourceCatalog, model.getProject());
            return ResponseEntity.ok()
                                 .header(HttpHeaders.CONTENT_TYPE, AbstractZipStreamingResponseBody.MEDIA_TYPE)
                                 .header(HttpHeaders.CONTENT_DISPOSITION, getAttachmentDisposition(model.getLabel(), "zip"))
                                 .body(new CatalogZipStreamingResponseBody(getSessionUser(), catalog.catBean, _archivePath));
        } catch (ServerException e) {
            log.error("An error occurred trying to retrieve the resource catalog for the model {}", model.getId(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private final String            _archivePath;
    private final ClaraModelService _service;
}
