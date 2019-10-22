/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.ClaraProcessingService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services;

import javax.annotation.Nonnull;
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
    @Nonnull
    String launchTrainingSession(final UserI user, final ClaraTrainconfig configuration);


    /**
     * Launches a training run using the indicated training configuration. This is launched in the
     * configuration object's primary project if it is shared into multiple projects.
     *
     * @param user     The user requesting the configuration.
     * @param configId The ID of the configuration object.
     *
     * @return A token that can be used to check the status of the Clara training run.
     */
    @Nonnull
    String launchTrainingSession(final UserI user, final String configId) throws NotFoundException;

    /**
     * Launches a training run using the training configuration associated with the indicated project
     * with the {@link ClaraTrainconfig#getType() specified type}.
     *
     * @param user      The user requesting the configuration.
     * @param project   The ID of the project for which you want to retrieve the Clara training configuration.
     * @param idOrLabel The ID or name within the project of the configuration object.
     *
     * @return A token that can be used to check the status of the Clara training run.
     */
    @Nonnull
    String launchTrainingSession(final UserI user, final String project, final String idOrLabel) throws NotFoundException;

    /**
     * Gets the status of the training session indicated by the ID.
     *
     * @param user      The user requesting the training session status.
     * @param sessionId The ID of the training session.
     *
     * @return The status of the specified training session.
     */
    @Nonnull
    String getSessionStatus(final UserI user, final String sessionId) throws NotFoundException;
}
