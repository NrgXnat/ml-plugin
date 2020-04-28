/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.impl.DefaultClaraManagementService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services.impl;

import static lombok.AccessLevel.PRIVATE;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jayway.jsonpath.PathNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.security.SecurityManager;
import org.nrg.xdat.security.helpers.Permissions;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
import org.nrg.xnatx.plugins.clara.services.ClaraConfigurationService;
import org.nrg.xnatx.plugins.collection.services.DatasetCollectionService;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Manages Clara data objects and operations.
 */
@Service
@Getter(PRIVATE)
@Accessors(prefix = "_")
@Slf4j
public class DefaultClaraConfigurationService extends AbstractManagementService<ClaraTrainconfig> implements ClaraConfigurationService {
    public DefaultClaraConfigurationService(final DatasetCollectionService collections, final SerializerService serializer, final NamedParameterJdbcTemplate template, final ClaraResources resources) {
        super(template, resources);
        _collections = collections;
        _serializer = serializer;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) throws ResourceAlreadyExistsException, DataFormatException {
        return createClaraObject(user, configuration);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final String template, final List<String> parameterized) throws ResourceAlreadyExistsException, DataFormatException {
        final ClaraTrainconfig claraTrainconfig = new ClaraTrainconfig();
        claraTrainconfig.setId(getNewExperimentId());
        claraTrainconfig.setUser(user);
        claraTrainconfig.setProject(project);
        claraTrainconfig.setLabel(label);
        claraTrainconfig.setConfiguration(template, parameterized);
        return createTrainingConfiguration(user, claraTrainconfig);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final String configuration, final String... parameterized) throws ResourceAlreadyExistsException, DataFormatException {
        return createTrainingConfiguration(user, project, label, configuration, Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final JsonNode configuration, final List<String> parameterized) throws ResourceAlreadyExistsException, DataFormatException {
        return createTrainingConfiguration(user, project, label, configuration.toString(), parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final JsonNode configuration, final String... parameterized) throws ResourceAlreadyExistsException, DataFormatException {
        return createTrainingConfiguration(user, project, label, configuration.toString(), Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, Map<String, String>> retrieveTrainingConfigurations(final UserI user) {
        return Permissions.getAllAccessibleExperimentsOfType(getTemplate(), user, ClaraTrainconfig.SCHEMA_ELEMENT_NAME, SecurityManager.READ);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, String> retrieveTrainingConfigurations(final UserI user, final String project) throws NotFoundException, InsufficientPrivilegesException {
        return getObjectsInProject(user, project);
    }

    @Nonnull
    @Override
    public ClaraTrainconfig retrieveTrainingConfiguration(final UserI user, final String id) throws NotFoundException {
        return retrieveClaraObject(user, id);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig retrieveTrainingConfiguration(@Nonnull final UserI user, @Nullable final String project, @Nonnull final String idOrLabel) throws NotFoundException {
        return retrieveClaraObject(user, project, idOrLabel);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) throws DataFormatException {
        return saveClaraObject(user, configuration);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String id, final String configuration, final List<String> parameterized) throws NotFoundException, DataFormatException {
        final ClaraTrainconfig claraTrainconfig = retrieveTrainingConfiguration(user, id);
        if (StringUtils.isNotBlank(configuration)) {
            claraTrainconfig.setConfiguration(configuration, parameterized);
        }
        return updateTrainingConfiguration(user, claraTrainconfig);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String id, final String configuration, final String... parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, id, configuration, Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String id, final JsonNode configuration, final List<String> parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, id, configuration.toString(), parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String id, final JsonNode configuration, final String... parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, id, configuration.toString(), Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final String configuration, final List<String> parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), configuration, parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final String configuration, final String... parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), configuration, Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final JsonNode configuration, final List<String> parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), configuration.toString(), parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final JsonNode configuration, final String... parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), configuration.toString(), Arrays.asList(parameterized));
    }

    @Nonnull
    @Override
    public ClaraTrainconfig updateTrainingConfigurationParameters(final UserI user, final String id, final List<String> parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, id, (String) null, parameterized);
    }

    @Nonnull
    @Override
    public ClaraTrainconfig updateTrainingConfigurationParameters(final UserI user, final String project, final String idOrLabel, final List<String> parameterized) throws NotFoundException, DataFormatException {
        return updateTrainingConfiguration(user, project, idOrLabel, (String) null, parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public JsonNode renderTrainingConfiguration(final UserI user, final String id, final Map<String, String> parameters) throws NotFoundException {
        final ClaraTrainconfig trainConfig   = retrieveTrainingConfiguration(user, id);
        final JsonNode         configuration = renderConfiguration(user, trainConfig, parameters);
        final JsonNode         dataset       = renderDataset(user, trainConfig, parameters);
        final ObjectNode       rendered      = new ObjectNode(getSerializer().getObjectMapper().getNodeFactory());
        rendered.set("configuration", configuration);
        rendered.set("dataset", dataset);
        return rendered;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public JsonNode renderTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final Map<String, String> parameters) throws NotFoundException {
        return renderTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), parameters);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTrainingConfiguration(final UserI user, final String id) throws NotFoundException {
        deleteClaraObject(user, id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTrainingConfiguration(final UserI user, final String project, final String idOrLabel) throws NotFoundException {
        deleteClaraObject(user, project, idOrLabel);
    }

    @Nonnull
    @Override
    protected ClaraTrainconfig retrieveClaraObject(final UserI user, final String id) throws NotFoundException {
        final ClaraTrainconfig claraTrainconfig = ClaraTrainconfig.getClaraTrainconfigsById(id, user, false);
        if (claraTrainconfig == null) {
            throw new NotFoundException("Could not find Clara training configuration with ID " + id);
        }
        return claraTrainconfig;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public JsonNode renderConfiguration(final UserI user, final ClaraTrainconfig trainConfig, final Map<String, String> parameters) {
        if (parameters.isEmpty()) {
            return trainConfig.getConfiguration().getJsonTemplate();
        }
        final Collection<String> parameterPaths = trainConfig.getConfiguration().getParameterPaths();
        if (!parameterPaths.containsAll(parameters.keySet())) {
            throw new ClaraException("User " + user.getUsername() + " tried to set the value for a JSON path that's not configured as parameterizable in the training configuration " + trainConfig.getId() + ": " + parameters.keySet().stream().filter(parameter -> !parameterPaths.contains(parameter)).collect(Collectors.joining(", ")));
        }
        try {
            return trainConfig.getConfiguration().render(parameters);
        } catch (PathNotFoundException e) {
            throw new ClaraException(user, e.getCause(), "Requested a JSON path that doesn't exist in the training configuration " + trainConfig.getId() + ": " + e.getMessage());
        } catch (IOException e) {
            throw new ClaraException(user, e.getCause(), "An error occurred trying to convert the JSON text to a node object:\n\n" + e.getMessage());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public JsonNode renderDataset(final UserI user, final ClaraTrainconfig trainConfig, final Map<String, String> parameters) throws NotFoundException {
        final Map<String, Integer>          partitions = deserialize(trainConfig.getDataset().getParameterizable(), PARAMETERIZABLE_MAP_REFERENCE);
        final List<HashMap<String, String>> collection = deserialize(getCollections().findById(user, trainConfig.getCollectionId()).getFiles(), COLLECTION_REFERENCE);

        // Allow overriding values in the stored partition with parameters for this training session.
        partitions.keySet().stream().filter(parameters::containsKey).forEach(key -> partitions.put(key, Integer.valueOf(parameters.get(key))));

        // The partition values must total 100 (for percentages) or the exact total of the collection.
        final int total     = partitions.values().stream().reduce(Integer::sum).orElse(0);
        final int itemCount = collection.size();
        if (total != 100 && total != itemCount) {
            throw new ClaraException("The partition values for training configuration " + trainConfig.getId() + " add up to " + total + ", but must total either 100 (as percentage) or the number of items in the specified data collection " + trainConfig.getCollectionId() + " (" + itemCount + ").");
        }

        // If total isn't the same as the number of items, convert the values to percentages of the number of items in the list.
        if (total != itemCount) {
            final Map<String, Integer> mapped   = partitions.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> Math.round(itemCount * ((float) entry.getValue() / 100))));
            final Integer              newTotal = mapped.values().stream().reduce(Integer::sum).orElseThrow(ClaraException::new);
            if (newTotal != itemCount) {
                final Map.Entry<String, Integer> entry = mapped.entrySet().stream().max(Comparator.comparingInt(Map.Entry::getValue)).orElseThrow(ClaraException::new);
                mapped.put(entry.getKey(), entry.getValue() + itemCount - newTotal);
            }
            partitions.clear();
            partitions.putAll(mapped);
        }

        Collections.shuffle(collection);
        final AtomicInteger                              offset      = new AtomicInteger();
        final Map<String, List<HashMap<String, String>>> partitioned = partitions.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> collection.subList(offset.get(), offset.addAndGet(entry.getValue()))));
        final ObjectNode                                 template    = (ObjectNode) trainConfig.getDataset().getJsonTemplate();
        for (final String key : partitioned.keySet()) {
            final List<HashMap<String, String>> partition = partitioned.get(key);
            final JsonNode                      value     = getSerializer().getObjectMapper().valueToTree(partition);
            template.set(key, value);
            template.put("num" + StringUtils.capitalize(key), partition.size());
        }
        return template;
    }

    private <T> T deserialize(final String serialized, final TypeReference<T> typeReference) {
        try {
            return getSerializer().deserializeJson(serialized, typeReference);
        } catch (IOException e) {
            throw new ClaraException(e, "An error occurred deserializing a value to the type " + typeReference + ". The value was: " + serialized);
        }
    }

    private static final TypeReference<HashMap<String, Integer>>           PARAMETERIZABLE_MAP_REFERENCE = new TypeReference<HashMap<String, Integer>>() {};
    private static final TypeReference<ArrayList<HashMap<String, String>>> COLLECTION_REFERENCE          = new TypeReference<ArrayList<HashMap<String, String>>>() {};

    private final DatasetCollectionService _collections;
    private final SerializerService        _serializer;
}
