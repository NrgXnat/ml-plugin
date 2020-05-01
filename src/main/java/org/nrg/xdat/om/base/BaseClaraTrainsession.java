/*
 * xnatx-clara: org.nrg.xdat.om.base.BaseClaraTrainsession
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xdat.om.base;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.action.ClientException;
import org.nrg.action.ServerException;
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.model.ClaraTrainsessionI;
import org.nrg.xdat.model.XnatAbstractresourceI;
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.om.SetsCollection;
import org.nrg.xdat.om.XnatResourcecatalog;
import org.nrg.xdat.om.base.auto.AutoClaraTrainsession;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;
import org.nrg.xnat.services.archive.CatalogService;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.springframework.core.io.InputStreamSource;

/**
 * Override of generated implementation of this class to provide JSON conversion methods.
 **/
@Slf4j
@SuppressWarnings({"DeprecatedIsStillUsed", "unused"})
public abstract class BaseClaraTrainsession extends AutoClaraTrainsession {
    public static final String       SESSION_FORMAT                 = "Clara Training Session";
    public static final String       STATUS_CREATED                 = "created";
    public static final String       STATUS_QUEUED                  = "queued";
    public static final String       STATUS_RUNNING                 = "running";
    public static final String       STATUS_FAILED                  = "failed";
    public static final String       STATUS_CANCELLED               = "cancelled";
    public static final String       STATUS_COMPLETED               = "completed";
    public static final List<String> CONTINUING_STATUSES            = Arrays.asList(STATUS_CREATED, STATUS_QUEUED, STATUS_RUNNING);
    public static final List<String> TERMINAL_STATUSES              = Arrays.asList(STATUS_FAILED, STATUS_CANCELLED, STATUS_COMPLETED);
    public static final String       CONFIGURATION_RESOURCE_NAME    = "Configuration";
    public static final String       CONFIGURATION_RESOURCE_FORMAT  = "JSON";
    public static final String       CONFIGURATION_RESOURCE_CONTENT = "Training and data configuration files";
    public static final String       RESULTS_RESOURCE_NAME          = "Results";
    public static final String       RESULTS_RESOURCE_FORMAT        = "Data";
    public static final String       RESULTS_RESOURCE_CONTENT       = "Final model checkpoints and other generated artifacts";

    public BaseClaraTrainsession(final ItemI item) {
        super(item);
        _helper = new ClaraResourceHelper<>(this);
        _serializer = XDAT.getSerializerService();
    }

    public BaseClaraTrainsession(final UserI user) {
        super(user);
        _helper = new ClaraResourceHelper<>(this);
        _serializer = XDAT.getSerializerService();
    }

    public BaseClaraTrainsession(final Hashtable properties, final UserI user) {
        super(properties, user);
        _helper = new ClaraResourceHelper<>(this);
        _serializer = XDAT.getSerializerService();
    }

    /**
     * @deprecated Use {@link #BaseClaraTrainsession(UserI)}.
     */
    @Deprecated
    public BaseClaraTrainsession() {
        _helper = new ClaraResourceHelper<>(this);
        _serializer = XDAT.getSerializerService();
    }

    public void preSave() throws Exception {
        super.preSave();
        final String trainconfigId = getTrainconfigId();
        if (StringUtils.isNotBlank(trainconfigId) && !ClaraTrainconfig.validateTrainconfigId(trainconfigId)) {
            throw new DataFormatException("Training sessions must be saved with either a valid training configuration ID or a blank value for that field: " + trainconfigId + " is neither blank nor a valid training configuration ID");
        }
        final String modelId = getModelId();
        if (StringUtils.isNotBlank(modelId) && !ClaraModel.validateModelId(modelId)) {
            throw new DataFormatException("Training sessions must be saved with either a valid model ID or a blank value for that field: " + modelId + " is neither blank nor a valid model ID");
        }
        final String collectionId = getCollectionId();
        if (StringUtils.isNotBlank(collectionId) && !SetsCollection.validateCollectionId(collectionId)) {
            throw new DataFormatException("Training sessions must be saved with either a valid collection ID or a blank value for that field: " + collectionId + " is neither blank nor a valid collection ID");
        }
    }

    /**
     * Sets the status value. This must be a {@link #CONTINUING_STATUSES valid status value}.
     *
     * @param status The status to set for the session.
     */
    @Override
    public void setStatus(final String status) {
        final String normalized = StringUtils.lowerCase(status);
        if (!CONTINUING_STATUSES.contains(normalized)) {
            throw new ClaraException("The value \"" + status + "\" is an invalid continuing status. You must specify one of the following values: " + StringUtils.join(CONTINUING_STATUSES, ", "));
        }
        super.setStatus(status);
    }

    /**
     * Finishes the training session by setting the status value and refreshing the associated
     * resources. The status must be a {@link #TERMINAL_STATUSES valid terminal status value}.
     *
     * @param user   The user marking the session as finished.
     * @param status The status to set for the session.
     */
    public void finish(final UserI user, final String status) {
        final String normalized = StringUtils.lowerCase(status);
        if (!TERMINAL_STATUSES.contains(normalized)) {
            throw new ClaraException("The value \"" + status + "\" is an invalid terminal status. You must specify one of the following values: " + StringUtils.join(TERMINAL_STATUSES, ", "));
        }
        super.setStatus(status);
        final CatalogService service = XDAT.getContextService().getBean(CatalogService.class);
        try {
            final String rootPath = getArchiveRootPath();
            getResources_resource().stream().map(resource -> ((XnatResourcecatalog) resource).getFullPath(rootPath)).forEach(resource -> refreshCatalog(user, resource));
        } catch (UnknownPrimaryProjectException e) {
            log.warn("An error occurred when user {} tried to find the root archive path for training session {}", user.getUsername(), getId());
        }
    }

    /**
     * Gets the parameters for the training session as a map of strings, where the map key is a
     * JSON path to an item in the training configuration template and the map value is the value to
     * be set for the item.
     *
     * @return A map of the parameters for the training session.
     */
    public Map<String, String> getParameterMap() {
        try {
            final String parameters = getParameters();
            return StringUtils.isBlank(parameters) ? Collections.emptyMap() : _serializer.deserializeJsonToMapOfStrings(parameters);
        } catch (IOException e) {
            log.warn("An error occurred trying to deserialize a JSON parameter map", e);
            return Collections.emptyMap();
        }
    }

    /**
     * Sets the parameters for the training session from a map of strings, where the map key is a
     * JSON path to an item in the training configuration template and the map value is the value to
     * be set for the item.
     *
     * @param parameters The parameters for the training session.
     */
    public void setParameterMap(final Map<String, String> parameters) {
        try {
            setParameters(_serializer.toJson(parameters == null || parameters.isEmpty() ? Collections.emptyMap() : parameters));
        } catch (IOException e) {
            log.warn("An error occurred trying to serialize a parameter map to JSON", e);
        }
    }

    /**
     * Gets the resource catalog for this model. If the catalog has not yet been created, a new
     * catalog is created (<b>user</b> must have sufficient permissions) and returned.
     *
     * @return The resource catalog for this model.
     */
    @Nullable
    public XnatResourcecatalog getSessionResource(final @Nullable UserI user, final String name, final String format, final String content) {
        return _helper.getClaraResource(user, name, format, content);
    }

    public Path getSessionData() {
        return _helper.getClaraResourceData();
    }

    /**
     * Adds the file or files indicated by the <b>paths</b> parameter to the resource catalog.
     *
     * @param user       The user adding data to the resource.
     * @param references One or more URIs indicating the data to add to the resource.
     *
     * @return The created or updated resource catalog.
     *
     * @throws ClaraException When an error occurs.
     */
    public XnatResourcecatalog setSessionData(final UserI user, final Map<String, InputStreamSource> references) throws ClaraException {
        return _helper.setClaraResourceData(user, CONFIGURATION_RESOURCE_NAME, CONFIGURATION_RESOURCE_FORMAT, CONFIGURATION_RESOURCE_CONTENT, references);
    }

    public List<XnatAbstractresourceI> getSessionResults() {
        return _helper.getResources();
    }

    /**
     * Creates the session results resource catalog.
     *
     * @param user The user adding data to the resource.
     *
     * @return The created resource catalog.
     *
     * @throws ClaraException When an error occurs.
     */
    public XnatResourcecatalog createSessionResults(final UserI user) throws ClaraException {
        return _helper.createClaraResource(user, RESULTS_RESOURCE_NAME, RESULTS_RESOURCE_FORMAT, RESULTS_RESOURCE_CONTENT);
    }

    /**
     * Adds the file or files indicated by the <b>paths</b> parameter to the resource catalog.
     *
     * @param user       The user adding data to the resource.
     * @param references One or more URIs indicating the data to add to the resource.
     *
     * @return The created or updated resource catalog.
     *
     * @throws ClaraException When an error occurs.
     */
    public XnatResourcecatalog setSessionResults(final UserI user, final String name, final String format, final String content, final Map<String, InputStreamSource> references) throws ClaraException {
        return _helper.setClaraResourceData(user, RESULTS_RESOURCE_NAME, RESULTS_RESOURCE_FORMAT, RESULTS_RESOURCE_CONTENT, references);
    }

    private void refreshCatalog(final UserI user, final String resource) {
        try {
            getCatalogService().refreshResourceCatalog(user, resource);
        } catch (ServerException | ClientException e) {
            log.warn("An error occurred when user {} tried to refresh the \"{}\" resource catalog for training session {}", user.getUsername(), resource, getId());
        }
    }

    private CatalogService getCatalogService() {
        if (_catalogService == null) {
            _catalogService = XDAT.getContextService().getBean(CatalogService.class);
        }
        return _catalogService;
    }

    private final ClaraResourceHelper<ClaraTrainsessionI> _helper;
    private final SerializerService                       _serializer;

    private CatalogService _catalogService;
}
