package org.nrg.xnatx.plugins.clara.services.impl;

import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static lombok.AccessLevel.PRIVATE;

@Service
@Getter(PRIVATE)
@Accessors(prefix = "_")
@Slf4j
public class DefaultClaraProcessingService implements ClaraProcessingService {

    @Override
    public String launch(final UserI user, final ClaraTrainconfig configuration) {
        final String launchId = Long.toString(new Date().getTime());
        _runs.put(launchId, configuration);
        return launchId;
    }

    @Override
    public String getRunStatus(final UserI user, final String runId) {
        log.debug("User {} requested the status of run {}", user.getUsername(), runId);
        return runId;
    }

    private final Map<String, ClaraTrainconfig> _runs = new HashMap<>();
}
