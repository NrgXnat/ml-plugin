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
import org.nrg.xdat.security.helpers.Users;
import org.nrg.xdat.security.user.exceptions.UserInitException;
import org.nrg.xdat.security.user.exceptions.UserNotFoundException;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.models.LaunchTrainingRequest;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Component;

@Component
@Getter
@Accessors(prefix = "_")
@Slf4j
public class LaunchTrainingRequestListener {
    public LaunchTrainingRequestListener(final ClaraProcessingService service) {
        _service = service;
    }

    @JmsListener(destination = "launchTrainingRequest")
    public void onMessageRequest(final Message<LaunchTrainingRequest> request) {
        final MessageHeaders headers = request.getHeaders();
        log.info("Handling launch training request: {}", headers.getId());
        headers.keySet().forEach(header -> log.info(" * {}: {}", header, headers.get(header)));
        onRequest(request.getPayload());
    }

    public void onRequest(final LaunchTrainingRequest request) {
        try {
            final UserI user = Users.getUser(request.getUsername());
            // Do the actual launch here.
            @SuppressWarnings("unused") final ClaraTrainsession session = getService().retrieveTrainingSession(user, request.getSessionId());
            log.info("Preparing to launch training for the session {} as user {} using model {}, data collection {}, and training configuration {} with the parameters: {}", request.getSessionId(), user.getUsername(), request.getModelId(), request.getCollectionId(), request.getConfigurationId(), request.getParameters().entrySet().stream().map(Object::toString).collect(joining(", ")));
        } catch (UserInitException | UserNotFoundException e) {
            throw new ClaraException("Unable to retrieve the user: " + request.getUsername());
        } catch (NotFoundException e) {
            throw new ClaraException("Unable to retrieve the training session: " + request.getSessionId());
        }
    }

    private final ClaraProcessingService _service;
}
