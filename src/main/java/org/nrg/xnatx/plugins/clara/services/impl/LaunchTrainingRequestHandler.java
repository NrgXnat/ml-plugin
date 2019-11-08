/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.impl.TrainingSessionLaunchListener
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services.impl;

import static java.util.stream.Collectors.joining;

import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraTrainsession;
import org.nrg.xdat.security.user.XnatUserProvider;
import org.nrg.xft.security.UserI;
import org.nrg.xnat.helpers.processing.handlers.AbstractProcessingOperationHandler;
import org.nrg.xnat.helpers.processing.handlers.Processes;
import org.nrg.xnat.services.messaging.processing.ProcessingOperationRequestData;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.models.LaunchTrainingRequestData;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.springframework.stereotype.Component;

@Component
@Processes(LaunchTrainingRequestData.class)
@Getter
@Accessors(prefix = "_")
@Slf4j
public class LaunchTrainingRequestHandler extends AbstractProcessingOperationHandler {
    public LaunchTrainingRequestHandler(final ClaraProcessingService service, final XnatUserProvider provider) {
        super(provider);
        _service = service;
    }

    @Override
    public void execute(final ProcessingOperationRequestData data) {
        final LaunchTrainingRequestData trainingRequest = (LaunchTrainingRequestData) data;
        try {
            final UserI user = getUser(data.getUsername());
            // Do the actual launch here.
            final ClaraTrainsession session = getService().retrieveTrainingSession(user, trainingRequest.getSessionId());
            log.info("Preparing to launch training for the session {} as user {} using model {}, data collection {}, and training configuration {} with the parameters: {}", session.getId(), user.getUsername(), trainingRequest.getModelId(), trainingRequest.getCollectionId(), trainingRequest.getConfigurationId(), data.getParameters().entrySet().stream().map(Object::toString).collect(joining(", ")));
        } catch (NotFoundException e) {
            throw new ClaraException("Unable to retrieve the training session: " + trainingRequest.getSessionId());
        }
    }

    private final ClaraProcessingService _service;
}
