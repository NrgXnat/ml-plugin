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
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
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
    public DefaultClaraProcessingService(final NamedParameterJdbcTemplate template, final ClaraResources resources) {
        super(template, resources, ClaraTrainconfig.SCHEMA_ELEMENT_NAME);
    }

    @Override
    public String launch(final UserI user, final ClaraTrainconfig configuration) {
        final String sessionId = Long.toString(new Date().getTime());
        _sessions.put(sessionId, configuration);
        log.debug("User {} launched training session with configuration {}/{}, assigned session ID {}", user.getUsername(), configuration.getProject(), StringUtils.defaultIfBlank(configuration.getType(), DEFAULT), sessionId);
        return sessionId;
    }

    @Override
    public String getSessionStatus(final UserI user, final String sessionId) {
        // TODO: This is not an implementation.
        log.debug("User {} requested the status of session {}", user.getUsername(), sessionId);
        return sessionId;
    }

    private static final String DEFAULT = "default";

    private final Map<String, ClaraTrainconfig> _sessions = new HashMap<>();
}
