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
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.event.EventUtils;
import org.nrg.xft.security.UserI;
import org.nrg.xft.utils.SaveItemHelper;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
import org.nrg.xnatx.plugins.clara.services.ClaraManagementService;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Manages Clara data objects and operations.
 */
@Service
@Getter(PRIVATE)
@Accessors(prefix = "_")
@Slf4j
public class DefaultClaraManagementService extends AbstractManagementService implements ClaraManagementService {
    public DefaultClaraManagementService(final ClaraProcessingService service, final SerializerService serializer, final NamedParameterJdbcTemplate template, final ClaraResources resources) {
        super(template, resources, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        _service = service;
        _serializer = serializer;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) {
        try {
            SaveItemHelper.authorizedSave(configuration, user, false, false, false, true, EventUtils.DEFAULT_EVENT(user, "Created new Clara training configuration for project " + configuration.getProject()));
            return retrieveTrainingConfiguration(user, configuration.getProject(), configuration.getType());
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

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public String launchTrainingSession(final UserI user, final String project) throws NotFoundException {
        log.info("Launching training session for project {}, triggered by user {}", project, user.getUsername());
        return getService().launch(user, retrieveTrainingConfiguration(user, project));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public String launchTrainingSession(final UserI user, final String project, final String idOrName) throws NotFoundException {
        log.info("Launching training session of type {} for project {}, triggered by user {}", idOrName, project, user.getUsername());
        return getService().launch(user, retrieveTrainingConfiguration(user, project, idOrName));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public String getTrainingSessionStatus(final UserI user, final String sessionId) throws NotFoundException {
        return _service.getSessionStatus(user, sessionId);
    }

    private final ClaraProcessingService     _service;
    private final SerializerService          _serializer;
}
