/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.impl.DefaultClaraProcessingService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services.impl;

import static lombok.AccessLevel.PRIVATE;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.config.exceptions.ConfigServiceException;
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.model.ClaraModelI;
import org.nrg.xdat.model.ClaraTrainconfigI;
import org.nrg.xdat.model.XnatImagescandataI;
import org.nrg.xdat.om.ClaraTrainsession;
import org.nrg.xdat.om.XnatImagescandata;
import org.nrg.xdat.om.XnatImagesessiondata;
import org.nrg.xdat.om.XnatResource;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
import org.nrg.xnatx.plugins.clara.services.ClaraConfigurationService;
import org.nrg.xnatx.plugins.clara.services.ClaraModelService;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.nrg.xnatx.plugins.collection.entities.DataCollection;
import org.nrg.xnatx.plugins.collection.services.DataCollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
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
    }

    @Nonnull
    @Override
    public ClaraTrainsession launchTrainingSession(final UserI user, final String label, final ClaraModelI model, final ClaraTrainconfigI configuration, final DataCollection collection, final Map<String, String> parameters) throws ResourceAlreadyExistsException {
        final ClaraTrainsession session = new ClaraTrainsession(user);
        try {
            final Date launchTime = new Date();
            session.setLaunchtime(launchTime);
            session.setLabel(StringUtils.isNotBlank(label) ? label : generateSessionLabel(model, configuration, collection, launchTime));
            session.setTrainconfig(configuration);
            session.setModel(model);
            session.setDataset(collection.getId());
            session.setParameterMap(parameters);
        } catch (Exception e) {
            throw new ClaraException(user, e, "An error occurred trying to create a Clara training session");
        }

        final ClaraTrainsession saved = createClaraObject(user, session);
        try {
            saved.setSessionData(user, Arrays.asList(new ByteArrayResource(_configurations.renderTrainingConfiguration(user, configuration.getId(), parameters).toString().getBytes()), new ByteArrayResource(getDataset(user, collection).getBytes())));
        } catch (NotFoundException ignored) {
            // Won't happen because we already have the configuration.
        }
        return saved;
    }

    @Nonnull
    @Override
    public ClaraTrainsession launchTrainingSession(final UserI user, final ClaraModelI model, final ClaraTrainconfigI configuration, final DataCollection collection, final Map<String, String> parameters) throws ResourceAlreadyExistsException {
        return launchTrainingSession(user, null, model, configuration, collection, parameters);
    }

    @Nonnull
    @Override
    public ClaraTrainsession launchTrainingSession(final UserI user, final String label, final String modelId, final String configurationId, final long collectionId, final Map<String, String> parameters) throws NotFoundException, ResourceAlreadyExistsException {
        try {
            return launchTrainingSession(user, label, _models.retrieveClaraModel(user, modelId), _configurations.retrieveTrainingConfiguration(user, configurationId), _collections.get(collectionId), parameters);
        } catch (org.nrg.framework.exceptions.NotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Nonnull
    @Override
    public ClaraTrainsession launchTrainingSession(final UserI user, final String modelId, final String configurationId, final long collectionId, final Map<String, String> parameters) throws NotFoundException, ResourceAlreadyExistsException {
        return launchTrainingSession(user, null, modelId, configurationId, collectionId, parameters);
    }

    @Nonnull
    @Override
    public String getSessionStatus(final UserI user, final String sessionId) throws NotFoundException {
        return retrieveClaraObject(user, sessionId).getStatus();
    }

    @Nonnull
    @Override
    public String setSessionStatus(final UserI user, final String sessionId, final String status) throws NotFoundException {
        final ClaraTrainsession session = retrieveClaraObject(user, sessionId);
        session.setStatus(status);
        saveClaraObject(user, session);
        return session.getStatus();
    }

    @Nonnull
    @Override
    public String annotateSession(final UserI user, final String sessionId, final String notes) throws NotFoundException {
        final ClaraTrainsession session = retrieveClaraObject(user, sessionId);
        session.setNotes(notes);
        return session.getStatus();
    }

    @Override
    protected ClaraTrainsession retrieveClaraObject(final UserI user, final String id) throws NotFoundException {
        final ClaraTrainsession claraTrainsession = ClaraTrainsession.getClaraTrainsessionsById(id, user, false);
        if (claraTrainsession == null) {
            throw new NotFoundException("Could not find Clara training session with ID " + id);
        }
        return claraTrainsession;
    }

    private String generateSessionLabel(final ClaraModelI model, final ClaraTrainconfigI configuration, final DataCollection collection, final Date launchTime) {
        return model.getLabel() + "-" + configuration.getLabel() + "-" + collection.getName() + "-" + launchTime.getTime();
    }

    private String getDataset(final UserI user, final DataCollection collection) {
        final ObjectNode rootNode = createObjectNode();
        rootNode.put("name", collection.getName());
        rootNode.put("description", collection.getDescription());

        // TODO: I presume all of the settings below will need to be configuration at some point.
        rootNode.put("reference", "https://www.med.upenn.edu/sbia/brats2017.html");
        rootNode.put("licence", "CC-BY-SA 4.0");
        rootNode.put("release", "2.0 04/05/2018");
        rootNode.put("tensorImageSize", "4D");
        final ObjectNode modality = createObjectNode();
        modality.put("0", "FLAIR");
        modality.put("1", "T1w");
        modality.put("2", "t1gd");
        modality.put("3", "T2w");
        final ObjectNode labels = createObjectNode();
        labels.put("0", "background");
        labels.put("1", "edema");
        labels.put("2", "non-enhancing tumor");
        labels.put("3", "enhancing tumour");

        final List<String> trainingExperiments = collection.getTrainingExperiments();
        final List<String> testExperiments     = collection.getTestExperiments();
        rootNode.put("numTraining", trainingExperiments.size());
        rootNode.put("numTest", testExperiments.size());

        final ArrayNode training = createArrayNode();
        training.addAll(trainingExperiments.stream().map(experiment -> {
            final ObjectNode entry = createObjectNode();
            entry.put("image", getImageResource(user, experiment));
            entry.put("label", getLabelResource(user, experiment));
            return entry;
        }).collect(Collectors.toList()));
        final ArrayNode test = createArrayNode();
        test.addAll(testExperiments.stream().map(experiment -> {
            final ObjectNode entry = createObjectNode();
            entry.put("image", getImageResource(user, experiment));
            return entry;
        }).collect(Collectors.toList()));
        rootNode.set("modality", modality);
        rootNode.set("labels", labels);
        rootNode.set("training", training);
        rootNode.set("test", test);
        try {
            return _serializer.toJson(rootNode);
        } catch (IOException e) {
            log.error("An error occurred trying to create dataset JSON for collection {}", collection.getId(), e);
            return "";
        }
    }

    private String getImageResource(final UserI user, final String experiment) {
        return getResource(user, experiment, scan -> StringUtils.equalsAnyIgnoreCase("T1w", scan.getType(), scan.getSeriesDescription(), scan.getSeriesClass()));
    }

    private String getLabelResource(final UserI user, final String experiment) {
        return getResource(user, experiment, scan -> StringUtils.equalsAnyIgnoreCase("Segmentation", scan.getType(), scan.getSeriesDescription(), scan.getSeriesClass()) || StringUtils.equalsAnyIgnoreCase("Annotation", scan.getType(), scan.getSeriesDescription(), scan.getSeriesClass()));
    }

    private String getResource(final UserI user, final String experiment, final Predicate<XnatImagescandataI> scanPredicate) {
        final XnatImagesessiondata         image    = XnatImagesessiondata.getXnatImagesessiondatasById(experiment, user, false);
        final Optional<XnatImagescandataI> found    = image.getScans_scan().stream().filter(scanPredicate).findAny();
        final XnatImagescandataI           scan     = found.orElseThrow(ClaraException::new);
        final XnatImagescandata            realScan = (XnatImagescandata) scan;
        try {
            return ((XnatResource) realScan.getFile().get(0)).getFullPath(XDAT.getSiteConfigurationProperty("archivePath"));
        } catch (ConfigServiceException e) {
            throw new ClaraException(e);
        }
    }

    private ObjectNode createObjectNode() {
        return _serializer.getObjectMapper().createObjectNode();
    }

    private ArrayNode createArrayNode() {
        return _serializer.getObjectMapper().createArrayNode();
    }

    private final ClaraModelService         _models;
    private final ClaraConfigurationService _configurations;
    private final DataCollectionService     _collections;
    private final SerializerService         _serializer;
}
