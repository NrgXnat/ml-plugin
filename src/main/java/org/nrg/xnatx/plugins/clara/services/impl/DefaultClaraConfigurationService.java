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

import com.fasterxml.jackson.databind.JsonNode;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;
import com.jayway.jsonpath.internal.JsonContext;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.nrg.framework.services.SerializerService;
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
    public DefaultClaraConfigurationService(final SerializerService serializer, final NamedParameterJdbcTemplate template, final ClaraResources resources) {
        super(template, resources);
        _serializer = serializer;
    }

    public static JsonNode getParameterizedJson(final SerializerService serializer, final JsonContext context, final Map<String, String> parameters) throws IOException {
        for (final String key : parameters.keySet()) {
            final JsonPath path = JsonPath.compile(key);
            try {
                final Object currentValue = context.read(path);
                final Object renderValue  = convertValue(parameters.get(key));
                // TODO: Set up validation to confirm that current and render values are compatible types, should be set, etc.
                log.debug("Setting path {}:\n\n * Current value: {}\n\nRender value: {} ({})", key, currentValue, renderValue, renderValue.getClass().getName());
                context.set(path, renderValue);
            } catch (PathNotFoundException e) {
                throw new PathNotFoundException(key, e);
            }
        }
        try {
            return serializer.deserializeJson(context.jsonString());
        } catch (IOException e) {
            throw new IOException(context.jsonString(), e);
        }
    }

    /**
     * Provided to detect object type of a value and convert to an instance of the appropriate class.
     * For example, a string like "3" is converted to an integer, "2.1" or "1e-4" is converted to a
     * double, "true" is converted to a boolean, and anything else is returned back as a string.
     *
     * @param value The value to be converted.
     *
     * @return An object containing the value in an instance of the appropriate class.
     */
    public static Object convertValue(final String value) {
        if (StringUtils.isBlank(value)) {
            return "";
        }
        if (isBoolean(value)) {
            return BooleanUtils.toBooleanObject(value);
        }
        if (isInteger(value)) {
            return NumberUtils.createInteger(value);
        }
        if (isDecimal(value)) {
            return NumberUtils.createDouble(value);
        }
        return value.trim();
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) throws ResourceAlreadyExistsException {
        return createClaraObject(user, configuration);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final String configuration, final List<String> parameterized) throws ResourceAlreadyExistsException {
        final ClaraTrainconfig claraTrainconfig = new ClaraTrainconfig();
        claraTrainconfig.setId(getNewExperimentId());
        claraTrainconfig.setUser(user);
        claraTrainconfig.setProject(project);
        claraTrainconfig.setLabel(label);
        claraTrainconfig.setConfiguration(configuration);
        claraTrainconfig.setParameterPaths(parameterized);
        return createTrainingConfiguration(user, claraTrainconfig);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final String configuration, final String... parameterized) throws ResourceAlreadyExistsException {
        return createTrainingConfiguration(user, project, label, configuration, Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final JsonNode configuration, final List<String> parameterized) throws ResourceAlreadyExistsException {
        return createTrainingConfiguration(user, project, label, configuration.toString(), parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final JsonNode configuration, final String... parameterized) throws ResourceAlreadyExistsException {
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
    public ClaraTrainconfig retrieveTrainingConfiguration(final UserI user, final String configId) throws NotFoundException {
        return retrieveClaraObject(user, configId);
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
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) {
        return saveClaraObject(user, configuration);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String configId, final String configuration, final List<String> parameterized) throws NotFoundException {
        final ClaraTrainconfig claraTrainconfig = retrieveTrainingConfiguration(user, configId);
        if (StringUtils.isNotBlank(configuration)) {
            claraTrainconfig.setConfiguration(configuration);
        }
        claraTrainconfig.setParameterPaths(parameterized);
        return updateTrainingConfiguration(user, claraTrainconfig);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String configId, final String configuration, final String... parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, configId, configuration, Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String configId, final JsonNode configuration, final List<String> parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, configId, configuration.toString(), parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String configId, final JsonNode configuration, final String... parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, configId, configuration.toString(), Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final String configuration, final List<String> parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), configuration, parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final String configuration, final String... parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), configuration, Arrays.asList(parameterized));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final JsonNode configuration, final List<String> parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), configuration.toString(), parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final JsonNode configuration, final String... parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel), configuration.toString(), Arrays.asList(parameterized));
    }

    @Nonnull
    @Override
    public ClaraTrainconfig updateTrainingConfigurationParameters(final UserI user, final String configId, final List<String> parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, configId, (String) null, parameterized);
    }

    @Nonnull
    @Override
    public ClaraTrainconfig updateTrainingConfigurationParameters(final UserI user, final String project, final String idOrLabel, final List<String> parameterized) throws NotFoundException {
        return updateTrainingConfiguration(user, project, idOrLabel, (String) null, parameterized);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public JsonNode renderTrainingConfiguration(final UserI user, final String configId, final Map<String, String> parameters) throws NotFoundException {
        final ClaraTrainconfig configuration = retrieveTrainingConfiguration(user, configId);
        if (parameters.isEmpty()) {
            return configuration.getJsonConfiguration();
        }
        final List<String> parameterPaths = configuration.getParameterPaths();
        if (!parameterPaths.containsAll(parameters.keySet())) {
            throw new ClaraException("User " + user.getUsername() + " tried to set the value for a JSON path that's not configured as parameterizable in the training configuration " + configId + ": " + parameters.keySet().stream().filter(parameter -> !parameterPaths.contains(parameter)).collect(Collectors.joining(", ")));
        }
        try {
            return getParameterizedJson(getSerializer(), (JsonContext) configuration.getDocumentContext(), parameters);
        } catch (PathNotFoundException e) {
            throw new ClaraException(user, e.getCause(), "Requested a JSON path that doesn't exist in the training configuration " + configId + ": " + e.getMessage());
        } catch (IOException e) {
            throw new ClaraException(user, e.getCause(), "An error occurred trying to convert the JSON text to a node object:\n\n" + e.getMessage());
        }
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
    public void deleteTrainingConfiguration(final UserI user, final String configId) throws NotFoundException {
        deleteClaraObject(user, configId);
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

    private static boolean isDecimal(final String value) {
        return value.matches(IS_DECIMAL) || value.matches(IS_EXPONENTIAL);
    }

    private static boolean isInteger(final String value) {
        return value.matches(IS_INTEGER);
    }

    private static boolean isBoolean(final String value) {
        return value.matches(IS_BOOLEAN);
    }

    private static final String IS_EXPONENTIAL = "^[-+]?[0-9]+[Ee][+-][0-9]+$";
    private static final String IS_DECIMAL     = "^[-+]?[0-9]*\\.[0-9]+$";
    private static final String IS_INTEGER     = "^[-+]?[0-9]+$";
    private static final String IS_BOOLEAN     = "^(true|TRUE|false|FALSE)$";

    private final SerializerService _serializer;
}
