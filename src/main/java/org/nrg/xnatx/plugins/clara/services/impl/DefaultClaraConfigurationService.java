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
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.event.EventUtils;
import org.nrg.xft.security.UserI;
import org.nrg.xft.utils.SaveItemHelper;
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
public class DefaultClaraConfigurationService extends AbstractManagementService implements ClaraConfigurationService {
    public DefaultClaraConfigurationService(final SerializerService serializer, final NamedParameterJdbcTemplate template, final ClaraResources resources) {
        super(template, resources, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        _serializer = serializer;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) {
        try {
            if (StringUtils.isBlank(configuration.getId())) {
                configuration.setId(getNewExperimentId());
            }
            final String configurationId = configuration.getId();
            SaveItemHelper.authorizedSave(configuration, user, false, false, false, true, EventUtils.DEFAULT_EVENT(user, "Created new Clara training configuration for project " + configuration.getProject()));
            return retrieveTrainingConfiguration(user, configurationId);
        } catch (ClaraException e) {
            throw e;
        } catch (Exception e) {
            throw new ClaraException(user, e, "An error occurred trying to save a new Clara training configuration");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final JsonNode configuration) {
        return createTrainingConfiguration(user, project, label, configuration.toString());
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final String configuration) {
        final ClaraTrainconfig claraTrainconfig = new ClaraTrainconfig();
        claraTrainconfig.setId(getNewExperimentId());
        claraTrainconfig.setUser(user);
        claraTrainconfig.setProject(project);
        claraTrainconfig.setLabel(label);
        claraTrainconfig.setConfiguration(configuration);
        return createTrainingConfiguration(user, claraTrainconfig);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, String> retrieveTrainingConfigurations(final UserI user, final String project) {
        // TODO: No permissions checks here
        return getObjectsInProject(project);
    }

    @Nonnull
    @Override
    public ClaraTrainconfig retrieveTrainingConfiguration(final UserI user, final String configId) throws NotFoundException {
        final ClaraTrainconfig claraTrainconfig = ClaraTrainconfig.getClaraTrainconfigsById(configId, user, false);
        if (claraTrainconfig == null) {
            throw new NotFoundException("Could not find Clara training configuration with ID " + configId);
        }
        return claraTrainconfig;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig retrieveTrainingConfiguration(@Nonnull final UserI user, @Nullable final String project, @Nonnull final String idOrLabel) throws NotFoundException {
        return retrieveTrainingConfiguration(user, resolveIdOrLabelInProject(project, idOrLabel));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateClaraTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) {
        // This looks weird, but there's really little difference between create and update operations.
        return createTrainingConfiguration(user, configuration);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateClaraTrainingConfiguration(final UserI user, final String configId, final JsonNode configuration) throws NotFoundException {
        final ClaraTrainconfig claraTrainconfig = retrieveTrainingConfiguration(user, configId);
        claraTrainconfig.setJsonConfiguration(configuration);
        return updateClaraTrainingConfiguration(user, claraTrainconfig);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraTrainconfig updateClaraTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final JsonNode configuration) throws NotFoundException {
        final ClaraTrainconfig claraTrainconfig = retrieveTrainingConfiguration(user, project, idOrLabel);
        claraTrainconfig.setJsonConfiguration(configuration);
        return updateClaraTrainingConfiguration(user, claraTrainconfig);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTrainingConfiguration(final UserI user, final String configId) throws NotFoundException {
        deleteTrainingConfiguration(user, null, configId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTrainingConfiguration(final UserI user, final String project, final String idOrLabel) throws NotFoundException {
        final ClaraTrainconfig config = retrieveTrainingConfiguration(user, project, idOrLabel);
        try {
            SaveItemHelper.authorizedDelete(config.getItem(), user, EventUtils.DEFAULT_EVENT(user, "Deleted Clara training configuration for project " + project));
        } catch (Exception e) {
            throw new ClaraException(user, e, getMessage("error.unknown", user.getUsername() + " deleting Clara training configuration " + idOrLabel + " in project " + project));
        }
    }

    private final SerializerService _serializer;
}
