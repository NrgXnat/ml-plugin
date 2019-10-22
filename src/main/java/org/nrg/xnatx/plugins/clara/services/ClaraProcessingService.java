/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.ClaraProcessingService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services;

import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.security.UserI;

public interface ClaraProcessingService {
    /**
     * Launches a session of the specified {@link ClaraTrainconfig training configuration}.
     *
     * @param user          The user requesting the training session launch.
     * @param configuration The configuration to use with the launch.
     *
     * @return A token that can be used to check the status of the training session.
     */
    String launch(final UserI user, final ClaraTrainconfig configuration);

    /**
     * Gets the status of the training session indicated by the ID.
     *
     * @param user      The user requesting the training session status.
     * @param sessionId The ID of the training session.
     *
     * @return The status of the specified training session.
     */
    String getSessionStatus(final UserI user, final String sessionId) throws NotFoundException;
}
