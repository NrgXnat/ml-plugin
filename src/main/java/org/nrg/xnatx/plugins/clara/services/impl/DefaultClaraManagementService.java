/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.impl.DefaultClaraManagementService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services.impl;

import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.event.EventUtils;
import org.nrg.xft.search.CriteriaCollection;
import org.nrg.xft.security.UserI;
import org.nrg.xft.utils.SaveItemHelper;
import org.nrg.xnatx.plugins.clara.services.ClaraManagementService;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

import static lombok.AccessLevel.PRIVATE;

/**
 * Manages Clara data objects and operations.
 */
@Service
@Getter(PRIVATE)
@Accessors(prefix = "_")
@Slf4j
public class DefaultClaraManagementService implements ClaraManagementService {
    public DefaultClaraManagementService(final ClaraProcessingService service) {
        _service = service;
    }

    /**
     * {@inheritDoc}
     */
    @Nullable
    @Transactional
    @Override
    public ClaraTrainconfig retrieveTrainingConfiguration(@Nonnull final UserI user, @Nonnull final String projectId) {
        return retrieveTrainingConfiguration(user, projectId, null);
    }

    /**
     * {@inheritDoc}
     */
    @Nullable
    @Override
    public ClaraTrainconfig retrieveTrainingConfiguration(@Nonnull final UserI user, @Nonnull final String projectId, @Nullable final String type) {
        final CriteriaCollection collection = new CriteriaCollection("AND");
        collection.addClause(ClaraTrainconfig.SCHEMA_ELEMENT_NAME + "/project", projectId);
        if (StringUtils.isNotBlank(type)) {
            collection.addClause(ClaraTrainconfig.SCHEMA_ELEMENT_NAME + "/type", type);
        }
        final List<ClaraTrainconfig> configs = ClaraTrainconfig.getClaraTrainconfigsByField(collection, user, false);
        return configs.size() > 0 ? configs.get(0) : null;
    }

    /**
     * {@inheritDoc}
     */
    @Nullable
    @Override
    public ClaraTrainconfig createTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) {
        try {
            SaveItemHelper.authorizedSave(configuration, user, false, false, false, true, EventUtils.DEFAULT_EVENT(user, "Created new Clara training configuration for project " + configuration.getProject()));
            return retrieveTrainingConfiguration(user, configuration.getProject(), configuration.getType());
        } catch (Exception e) {
            log.error("An error occurred trying to save a new Clara training configuration", e);
            return null;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Nullable
    @Override
    public ClaraTrainconfig updateClaraTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) {
        return createTrainingConfiguration(user, configuration);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTrainingConfiguration(final UserI user, final String projectId) {
        deleteTrainingConfiguration(user, projectId, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTrainingConfiguration(final UserI user, final String projectId, final String type) {
        final ClaraTrainconfig config = StringUtils.isNotBlank(type) ? retrieveTrainingConfiguration(user, projectId, type) : retrieveTrainingConfiguration(user, projectId);
        if (config != null) {
            try {
                SaveItemHelper.authorizedDelete(config.getItem(), user, EventUtils.DEFAULT_EVENT(user, "Deleted Clara training configuration for project " + projectId));
            } catch (Exception e) {
                log.error("An error occurred trying to delete the Clara training configuration " + config.getId(), e);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String launchTrainingSession(final UserI user, final String projectId) {
        log.info("Launching training session for project {}, triggered by user {}", projectId, user.getUsername());
        return getService().launch(user, retrieveTrainingConfiguration(user, projectId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String launchTrainingSession(final UserI user, final String projectId, final String type) {
        log.info("Launching training session of type {} for project {}, triggered by user {}", type, projectId, user.getUsername());
        return getService().launch(user, retrieveTrainingConfiguration(user, projectId, type));
    }

    @Override
    public String getTrainingSessionStatus(final UserI user, final String sessionId) {
        return _service.getSessionStatus(user, sessionId);
    }

    private final ClaraProcessingService _service;
}
