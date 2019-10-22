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


import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nonnull;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
import org.nrg.xnatx.plugins.clara.services.ClaraConfigurationService;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@Getter(PRIVATE)
@Accessors(prefix = "_")
@Slf4j
public class DefaultClaraProcessingService extends AbstractManagementService implements ClaraProcessingService {
    @Autowired
    public DefaultClaraProcessingService(final ClaraConfigurationService service, final NamedParameterJdbcTemplate template, final ClaraResources resources) {
        super(template, resources, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
        _service = service;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public String launchTrainingSession(final UserI user, final ClaraTrainconfig configuration) {
        final String sessionId = Long.toString(new Date().getTime());
        _sessions.put(sessionId, configuration);
        log.debug("User {} launched training session with configuration {}/{}, assigned session ID {}", user.getUsername(), configuration.getProject(), StringUtils.defaultIfBlank(configuration.getType(), DEFAULT), sessionId);
        return sessionId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public String launchTrainingSession(final UserI user, final String project) throws NotFoundException {
        log.info("Launching training session for project {}, triggered by user {}", project, user.getUsername());
        return launchTrainingSession(user, getService().retrieveTrainingConfiguration(user, project));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public String launchTrainingSession(final UserI user, final String project, final String idOrName) throws NotFoundException {
        log.info("Launching training session of type {} for project {}, triggered by user {}", idOrName, project, user.getUsername());
        return launchTrainingSession(user, getService().retrieveTrainingConfiguration(user, project, idOrName));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public String getSessionStatus(final UserI user, final String sessionId) throws NotFoundException {
        if (getSessions().containsKey(sessionId)) {
            return sessionId;
        }
        throw new NotFoundException(sessionId);
    }

    private static final String DEFAULT = "default";

    private final Map<String, ClaraTrainconfig> _sessions = new HashMap<>();

    private final ClaraConfigurationService _service;
}
