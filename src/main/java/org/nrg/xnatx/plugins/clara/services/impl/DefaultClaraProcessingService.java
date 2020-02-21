/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.impl.DefaultClaraProcessingService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services.impl;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toMap;
import static lombok.AccessLevel.PRIVATE;
import static org.nrg.xdat.om.base.BaseClaraTrainsession.STATUS_CREATED;
import static org.nrg.xdat.om.base.BaseClaraTrainsession.STATUS_QUEUED;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.nrg.action.ServerException;
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.bean.CatCatalogBean;
import org.nrg.xdat.model.CatCatalogMetafieldI;
import org.nrg.xdat.model.CatEntryI;
import org.nrg.xdat.model.ClaraModelI;
import org.nrg.xdat.model.ClaraTrainconfigI;
import org.nrg.xdat.model.XnatImagescandataI;
import org.nrg.xdat.om.ClaraTrainsession;
import org.nrg.xdat.om.XnatImagescandata;
import org.nrg.xdat.om.XnatImagesessiondata;
import org.nrg.xdat.om.XnatResourcecatalog;
import org.nrg.xdat.om.base.BaseXnatExperimentdata;
import org.nrg.xdat.security.SecurityManager;
import org.nrg.xdat.security.helpers.Permissions;
import org.nrg.xft.security.UserI;
import org.nrg.xnat.services.messaging.processing.ProcessingOperationRequest;
import org.nrg.xnat.utils.CatalogUtils;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.models.DataSetExperiment;
import org.nrg.xnatx.plugins.clara.models.DataSetModel;
import org.nrg.xnatx.plugins.clara.models.LaunchTrainingRequestData;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
import org.nrg.xnatx.plugins.clara.services.ClaraConfigurationService;
import org.nrg.xnatx.plugins.clara.services.ClaraModelService;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.nrg.xnatx.plugins.collection.entities.DataCollection;
import org.nrg.xnatx.plugins.collection.services.DataCollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@Getter(PRIVATE)
@Accessors(prefix = "_")
@Slf4j
public class DefaultClaraProcessingService extends AbstractManagementService<ClaraTrainsession> implements ClaraProcessingService {
    @Autowired
    public DefaultClaraProcessingService(final ClaraModelService models, final ClaraConfigurationService configurations, final DataCollectionService collections, final NamedParameterJdbcTemplate template, final SerializerService serializer, final ClaraResources resources) {
        super(template, resources);
        _models = models;
        _configurations = configurations;
        _collections = collections;
        _serializer = serializer;
        _nullMessage = getMessage("processing.messages.null");
    }

    public static String generateTrainingSessionLabel(final ClaraModelI model, final ClaraTrainconfigI configuration, final DataCollection collection, final Date launchTime) {
        return model.getLabel() + "-" + configuration.getLabel() + "-" + collection.getName() + "-" + launchTime.getTime();
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainsession launchTrainingSession(final UserI user, final LaunchTrainingRequestData launchModel) throws NotFoundException, ResourceAlreadyExistsException {
        return launchTrainingSession(user,
                                     launchModel.getProcessingId(),
                                     launchModel.getLabel(),
                                     getModels().retrieveClaraModel(user, launchModel.getModelId()),
                                     getConfigurations().retrieveTrainingConfiguration(user, launchModel.getConfigurationId()),
                                     getCollections().retrieve(launchModel.getCollectionId()),
                                     launchModel.getParameters());
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainsession launchTrainingSession(final UserI user, final String processingId, final String label, final ClaraModelI model, final ClaraTrainconfigI configuration, final DataCollection collection, final Map<String, String> submitted) throws ResourceAlreadyExistsException {
        final Map<String, String> parameters = ObjectUtils.defaultIfNull(submitted, Collections.emptyMap());
        final ClaraTrainsession saved = createTrainingSession(user, processingId, label, model, configuration, collection, parameters, session -> {
            try {
                final JsonNode                       node      = _configurations.renderTrainingConfiguration(user, configuration.getId(), parameters);
                final DataSetModel                   dataset   = getDataset(user, collection);
                final Map<String, InputStreamSource> resources = new HashMap<>();
                resources.put("config_train.json", new ByteArrayResource(node.toString().getBytes()));
                resources.put("dataset.json", new ByteArrayResource(_serializer.toJson(dataset).getBytes()));
                session.setSessionData(user, resources);
            } catch (NotFoundException | IOException ignored) {
                // Won't happen because we already have the configuration.
            }
        });
        return queueTrainingSession(user, saved);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainsession launchTrainingSession(final UserI user, final String processingId, final String label, final String modelId, final String configurationId, final long collectionId, final Map<String, String> parameters) throws NotFoundException, ResourceAlreadyExistsException {
        try {
            return launchTrainingSession(user, processingId, label, _models.retrieveClaraModel(user, modelId), _configurations.retrieveTrainingConfiguration(user, configurationId), _collections.get(collectionId), parameters);
        } catch (org.nrg.framework.exceptions.NotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainsession launchTrainingSession(final UserI user, final String processingId, final String modelId, final String configurationId, final long collectionId, final Map<String, String> parameters) throws NotFoundException, ResourceAlreadyExistsException {
        return launchTrainingSession(user, processingId, null, modelId, configurationId, collectionId, parameters);
    }

    @Nonnull
    @Override
    public DataSetModel renderDataSet(final UserI user, final long collectionId) throws NotFoundException, InsufficientPrivilegesException {
        try {
            final DataCollection collection = _collections.get(collectionId);
            if (!Permissions.canReadProject(getJdbcTemplate(), user, collection.getProjectId())) {
                throw new InsufficientPrivilegesException(user.getUsername(), collection.getProjectId(), Collections.singletonList(Long.toString(collectionId)));
            }
            return getDataset(user, collection);
        } catch (org.nrg.framework.exceptions.NotFoundException e) {
            throw new NotFoundException("No collection with ID " + collectionId + " found.");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ClaraTrainsession queueTrainingSession(final UserI user, final String sessionId) throws NotFoundException {
        return queueTrainingSession(user, retrieveTrainingSession(user, sessionId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ClaraTrainsession queueTrainingSession(final UserI user, final String project, final String idOrLabel) throws NotFoundException {
        return queueTrainingSession(user, retrieveTrainingSession(user, resolveIdOrLabelInProject(project, idOrLabel)));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ClaraTrainsession queueTrainingSession(final UserI user, final ClaraTrainsession session) {
        session.setStatus(STATUS_QUEUED);
        saveClaraObject(user, session);
        final String sessionId = session.getId();

        final Map<String, String> parameterMap = session.getParameterMap();
        parameterMap.put("session", sessionId);
        parameterMap.put("model", session.getModel_ModelId());
        parameterMap.put("project", session.getProject());

        final LaunchTrainingRequestData data = LaunchTrainingRequestData.builder()
                                                                        .processingId(session.getProcessingId())
                                                                        .label(session.getLabel())
                                                                        .sessionId(sessionId)
                                                                        .modelId(session.getModel_ModelId())
                                                                        .configurationId(session.getTrainconfig_TrainconfigId())
                                                                        .collectionId((Long) session.getDataset())
                                                                        .username(user.getUsername())
                                                                        .parameters(parameterMap)
                                                                        .build();
        XDAT.sendJmsRequest(ProcessingOperationRequest.wrap(data));
        return ClaraTrainsession.getClaraTrainsessionsById(sessionId, user, false);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public String getSessionStatus(final UserI user, final String sessionId) throws NotFoundException {
        return retrieveClaraObject(user, sessionId).getStatus();
    }

    @Nonnull
    @Override
    public String getSessionStatus(final UserI user, final String project, final String idOrLabel) throws NotFoundException {
        return getSessionStatus(user, resolveIdOrLabelInProject(project, idOrLabel));
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public String setSessionStatus(final UserI user, final String sessionId, final String status) throws NotFoundException {
        final ClaraTrainsession session = retrieveClaraObject(user, sessionId);
        session.setStatus(status);
        saveClaraObject(user, session);
        return session.getStatus();
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public String setSessionStatus(final UserI user, final String project, final String idOrLabel, final String status) throws NotFoundException {
        return setSessionStatus(user, resolveIdOrLabelInProject(project, idOrLabel), status);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public String getSessionAnnotation(final UserI user, final String sessionId) throws NotFoundException {
        return retrieveClaraObject(user, sessionId).getNotes();
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public String getSessionAnnotation(final UserI user, final String project, final String idOrLabel) throws NotFoundException {
        return getSessionAnnotation(user, resolveIdOrLabelInProject(project, idOrLabel));
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public String annotateSession(final UserI user, final String sessionId, final String notes) throws NotFoundException {
        final ClaraTrainsession session = retrieveClaraObject(user, sessionId);
        session.setNotes(notes);
        return session.getStatus();
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public String annotateSession(final UserI user, final String project, final String idOrLabel, final String notes) throws NotFoundException {
        return annotateSession(user, resolveIdOrLabelInProject(project, idOrLabel), notes);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, Map<String, Map<String, String>>> findSessionsByStatus(final UserI user, final String project, final String... statuses) throws NotFoundException, InsufficientPrivilegesException {
        return findSessionsByStatus(user, project, Arrays.asList(statuses));
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, Map<String, Map<String, String>>> findSessionsByStatus(final UserI user, final String project, final List<String> statuses) throws NotFoundException, InsufficientPrivilegesException {
        verifyUserProjectAccess(user, project);
        return getTemplate().queryForList(QUERY_SESSIONS_IN_PROJECT_BY_STATUS, new MapSqlParameterSource("project", project).addValue("statuses", statuses)).stream()
                            .collect(groupingBy(session -> (String) session.get("status"),
                                                mapping(session -> getSessionModel(user, (String) session.get("id")),
                                                        toMap(session -> (String) session.get("id"), Function.identity()))));
    }

    /**
     * {@inheritDoc}
     */
    @SafeVarargs
    @Nonnull
    @Override
    public final ClaraTrainsession createTrainingSession(final UserI user, final ClaraTrainsession session, final Consumer<ClaraTrainsession>... presaves) throws ResourceAlreadyExistsException {
        final ClaraTrainsession created = createClaraObject(user, session);

        Arrays.stream(presaves).forEach(presave -> presave.accept(created));
        created.createSessionResults(user);

        final ClaraTrainsession resourced = ClaraTrainsession.getClaraTrainsessionsById(created.getId(), user, false);
        if (resourced == null) {
            throw new ClaraException("Tried to save the Clara training session with ID " + created.getId() + " but trying to retrieve the saved object resulted in null");
        }
        return resourced;
    }

    /**
     * {@inheritDoc}
     */
    @SafeVarargs
    @Nonnull
    @Override
    public final ClaraTrainsession createTrainingSession(final UserI user, final String processingId, final String label, final ClaraModelI model, final ClaraTrainconfigI configuration, final DataCollection collection, final Map<String, String> parameters, final Consumer<ClaraTrainsession>... presaves) throws ResourceAlreadyExistsException {
        final String project = model.getProject();
        if (Stream.of(project, configuration.getProject(), collection.getProjectId()).distinct().count() != 1) {
            throw new ClaraException(getMessage("processing.messages.mismatchedProjects", project, configuration.getProject(), collection.getProjectId()));
        }

        final ClaraTrainsession session = new ClaraTrainsession(user);
        try {
            final Date launchTime = new Date();
            session.setProcessingId(processingId);
            session.setLaunchtime(launchTime);
            session.setLabel(StringUtils.isNotBlank(label) ? label : generateTrainingSessionLabel(model, configuration, collection, launchTime));
            session.setProject(project);
            session.setTrainconfig(configuration);
            session.setModel(model);
            session.setDataset(collection.getId());
            session.setStatus(STATUS_CREATED);
            session.setParameterMap(parameters);
        } catch (Exception e) {
            throw new ClaraException(user, e, getMessage("processing.messages.error"));
        }

        return createTrainingSession(user, session, presaves);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, Map<String, String>> retrieveTrainingSessions(final UserI user) {
        return Permissions.getAllAccessibleExperimentsOfType(getTemplate(), user, ClaraTrainsession.SCHEMA_ELEMENT_NAME, SecurityManager.READ);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, Map<String, String>> retrieveTrainingSessions(final UserI user, final String project) throws NotFoundException, InsufficientPrivilegesException {
        final Set<String> sessionIds = getObjectsInProject(user, project).keySet();
        return getSessionModels(user, sessionIds);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainsession retrieveTrainingSession(final UserI user, final String sessionId) throws NotFoundException {
        return retrieveClaraObject(user, sessionId);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainsession retrieveTrainingSession(final UserI user, final String project, final String idOrLabel) throws NotFoundException {
        return retrieveClaraObject(user, project, idOrLabel);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainsession updateTrainingSession(final UserI user, final ClaraTrainsession session) {
        return saveClaraObject(user, session);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTrainingSession(final UserI user, final String sessionId) throws NotFoundException {
        deleteClaraObject(user, sessionId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTrainingSession(final UserI user, final String project, final String idOrLabel) throws NotFoundException {
        deleteClaraObject(user, project, idOrLabel);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    protected ClaraTrainsession retrieveClaraObject(final UserI user, final String id) throws NotFoundException {
        final ClaraTrainsession claraTrainsession = ClaraTrainsession.getClaraTrainsessionsById(id, user, false);
        if (claraTrainsession == null) {
            throw new NotFoundException("Could not find Clara training session with ID " + id);
        }
        return claraTrainsession;
    }

    private DataSetModel getDataset(final UserI user, final DataCollection collection) {
        final DataSetModel model = new DataSetModel();
        model.setName(collection.getName());
        model.setDescription(collection.getDescription());
        final String imagesTag = collection.getImageSeriesDescription();
        final String labelsTag = collection.getLabelSeriesDescription();

        model.getTraining().addAll(collection.getTrainingExperiments().stream().filter(this::checkImageSessionObjectExistsById).map(experiment -> new DataSetExperiment(getResource(user, experiment, imagesTag), getResource(user, experiment, labelsTag))).collect(Collectors.toList()));
        model.getValidation().addAll(collection.getValidationExperiments().stream().filter(this::checkImageSessionObjectExistsById).map(experiment -> new DataSetExperiment(getResource(user, experiment, imagesTag), getResource(user, experiment, labelsTag))).collect(Collectors.toList()));
        model.getTest().addAll(collection.getTestExperiments().stream().map(experiment -> getResource(user, experiment, imagesTag)).collect(Collectors.toList()));

        // TODO: I presume all of the settings below will need to be configuration at some point.
        model.setReference("https://www.med.upenn.edu/sbia/brats2017.html");
        model.setLicence("CC-BY-SA 4.0");
        model.setRelease("2.0 04/05/2018");
        model.setTensorImageSize("4D");
        model.getModality().put("0", "FLAIR");
        model.getModality().put("1", "T1w");
        model.getModality().put("2", "t1gd");
        model.getModality().put("3", "T2w");
        model.getLabels().put("0", "background");
        model.getLabels().put("1", "edema");
        model.getLabels().put("2", "non-enhancing tumor");
        model.getLabels().put("3", "enhancing tumour");

        return model;
    }

    private String getResource(final UserI user, final String experiment, final String tag) {
        final XnatImagesessiondata image = XnatImagesessiondata.getXnatImagesessiondatasById(experiment, user, false);
        if (image == null) {
            log.warn("User {} requested a resource from experiment with ID {} but that ID does not exist (at least not as an image session)", user.getUsername(), experiment);
            return _nullMessage;
        }
        final Optional<XnatImagescandataI> found = image.getScans_scan().stream().filter(scan -> StringUtils.equalsAnyIgnoreCase(tag, scan.getType(), scan.getSeriesDescription(), scan.getSeriesClass())).findAny();
        if (!found.isPresent()) {
            log.warn("Session {} does not have a scan matching the tag {}, this probably means the data collection is not configured properly", experiment, tag);
            return _nullMessage;
        }
        final XnatImagescandata scan = (XnatImagescandata) found.get();
        try {
            final Optional<XnatResourcecatalog> tryCatalog = scan.getFile().stream()
                                                                 .filter(resource -> resource instanceof XnatResourcecatalog && StringUtils.equalsAny("NIFTI", resource.getLabel(), ((XnatResourcecatalog) resource).getFormat()))
                                                                 .map(XnatResourcecatalog.class::cast)
                                                                 .findAny();
            if (tryCatalog.isPresent()) {
                final CatalogUtils.CatalogData catalogData = CatalogUtils.CatalogData.getOrCreateAndClean(image.getArchiveRootPath(), tryCatalog.get(), true, image.getProject());
                final CatCatalogBean           catalog     = catalogData.catBean;
                final Optional<CatCatalogMetafieldI> tryLocation = catalog.getMetafields_metafield().stream().filter(field -> StringUtils.equals("CATALOG_LOCATION", field.getName())).findAny();
                final String                         parentPath;
                if (tryLocation.isPresent()) {
                    parentPath = tryLocation.get().getMetafield();
                } else {
                    // TODO: Find another way to get this.
                    parentPath = "";
                }
                for (final CatEntryI entry : catalog.getEntries_entry()) {
                    final String uri = entry.getUri();
                    if (StringUtils.isNotBlank(uri)) {
                        return StringUtils.substringAfter(Paths.get(parentPath, uri).toString(), "arc001/");
                    }
                }
            }
        } catch (BaseXnatExperimentdata.UnknownPrimaryProjectException | ServerException e) {
            throw new ClaraException(e);
        }
        return "";
    }

    @Nonnull
    private Map<String, Map<String, String>> getSessionModels(final UserI user, final Set<String> sessionIds) {
        return sessionIds.stream().collect(toMap(Function.identity(), sessionId -> getSessionModel(user, sessionId)));
    }

    @Nonnull
    private Map<String, String> getSessionModel(final UserI user, final String sessionId) {
        final Map<String, String> attributes = new HashMap<>();
        try {
            final ClaraTrainsession session = retrieveTrainingSession(user, sessionId);
            attributes.put("id", session.getId());
            attributes.put("label", session.getLabel());
            attributes.put("modelId", session.getModel_ModelId());
            attributes.put("collectionId", Long.toString((Long) ObjectUtils.defaultIfNull(session.getDataset(), 0L)));
            attributes.put("configId", session.getTrainconfig_TrainconfigId());
            attributes.put("status", session.getStatus());
            attributes.put("processingId", session.getProcessingId());
            attributes.put("parameters", session.getParameters());
        } catch (NotFoundException e) {
            log.warn("Got not found for session ID {}", sessionId);
        }
        return attributes;
    }

    private static final String QUERY_SESSIONS_IN_PROJECT_BY_STATUS = "SELECT "
                                                                      + "    status, "
                                                                      + "    id, "
                                                                      + "    coalesce(s.label, e.label) AS label "
                                                                      + "FROM "
                                                                      + "    xnat_experimentdata e "
                                                                      + "    LEFT JOIN xnat_experimentdata_share s ON e.id = s.sharing_share_xnat_experimentda_id AND s.project = :project "
                                                                      + "    LEFT JOIN xdat_meta_element m ON e.extension = m.xdat_meta_element_id "
                                                                      + "WHERE "
                                                                      + "    m.element_name = '" + ClaraTrainsession.SCHEMA_ELEMENT_NAME + "' AND "
                                                                      + "    (e.project = :project OR s.project = :project) AND "
                                                                      + "    status IN (:statuses)";

    private final ClaraModelService         _models;
    private final ClaraConfigurationService _configurations;
    private final DataCollectionService     _collections;
    private final SerializerService         _serializer;
    private final String                    _nullMessage;
}
