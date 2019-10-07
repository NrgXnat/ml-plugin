/*
 * xnatx-clara-plugin: org.nrg.xnat.plugins.clara.services.ClaraManagementService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services;

import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.security.UserI;

public interface ClaraManagementService {
    /**
     * Creates the submitted training configuration.
     *
     * @param user          The user requesting the configuration.
     * @param configuration The configuration to be created.
     *
     * @return The newly created Clara training configuration.
     */
    ClaraTrainconfig createClaraTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration);

    /**
     * Gets the primary training configuration associated with the indicated project (indicated by no
     * value set for the {@link ClaraTrainconfig#getType()}.
     *
     * @param user      The user requesting the configuration.
     * @param projectId The ID of the project for which you want to retrieve the Clara training configuration.
     *
     * @return The Clara training configuration for the indicated project, null if not found.
     */
    ClaraTrainconfig retrieveClaraTrainingConfiguration(final UserI user, final String projectId);

    /**
     * Gets the training configuration associated with the indicated project with the {@link
     * ClaraTrainconfig#getType() specified type}.
     *
     * @param user      The user requesting the configuration.
     * @param projectId The ID of the project for which you want to retrieve the Clara training configuration.
     * @param type      The configuration type on which to filter.
     *
     * @return The Clara training configuration for the indicated project and type, null if not found.
     */
    ClaraTrainconfig retrieveClaraTrainingConfiguration(final UserI user, final String projectId, final String type);

    /**
     * Creates the submitted training configuration in the indicated project.
     *
     * @param user          The user requesting the configuration.
     * @param configuration The configuration to be created.
     *
     * @return The newly created Clara training configuration.
     */
    ClaraTrainconfig updateClaraTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration);

    /**
     * Deletes the primary training configuration associated with the indicated project (indicated by no
     * value set for the {@link ClaraTrainconfig#getType()}.
     *
     * @param user      The user requesting the configuration.
     * @param projectId The ID of the project for which you want to retrieve the Clara training configuration.
     */
    void deleteClaraTrainingConfiguration(final UserI user, final String projectId);

    /**
     * Deletes the training configuration associated with the indicated project with the {@link
     * ClaraTrainconfig#getType() specified type}.
     *
     * @param user      The user requesting the configuration.
     * @param projectId The ID of the project for which you want to retrieve the Clara training configuration.
     * @param type      The configuration type on which to filter.
     */
    void deleteClaraTrainingConfiguration(final UserI user, final String projectId, final String type);

    /**
     * Launches a training run using the primary training configuration associated with the indicated project
     * (indicated by no value set for the {@link ClaraTrainconfig#getType()}.
     *
     * @param user      The user requesting the configuration.
     * @param projectId The ID of the project for which you want to retrieve the Clara training configuration.
     *
     * @return A token that can be used to check the status of the Clara training run.
     */
    String launchClaraTrainingRun(final UserI user, final String projectId);

    /**
     * Launches a training run using the training configuration associated with the indicated project
     * with the {@link ClaraTrainconfig#getType() specified type}.
     *
     * @param user      The user requesting the configuration.
     * @param projectId The ID of the project for which you want to retrieve the Clara training configuration.
     * @param type      The configuration type on which to filter.
     *
     * @return A token that can be used to check the status of the Clara training run.
     */
    String launchClaraTrainingRun(final UserI user, final String projectId, final String type);

    /**
     * Gets the status of a training run launched via the {@link #launchClaraTrainingRun(UserI, String)}
     * or {@link #launchClaraTrainingRun(UserI, String, String)} methods.
     *
     * @param user  The user requesting the configuration.
     * @param runId The ID of the training run to be retrieved.
     *
     * @return A token that can be used to check the status of the Clara training run.
     */
    String getClaraTrainingRunStatus(final UserI user, final String runId);
}
