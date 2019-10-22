/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.ClaraManagementService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import javax.annotation.Nonnull;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.security.UserI;

public interface ClaraConfigurationService {
    /**
     * Creates the submitted training configuration.
     *
     * @param user          The user requesting the configuration.
     * @param configuration The configuration to be created.
     *
     * @return The newly created Clara training configuration.
     */
    @Nonnull
    ClaraTrainconfig createTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration);

    /**
     * Creates the submitted training configuration from JSON.
     *
     * @param user          The user requesting the configuration.
     * @param project       The ID of the configuration's project.
     * @param label         The configuration label.
     * @param configuration The configuration to be created.
     *
     * @return The newly created Clara training configuration.
     */
    @Nonnull
    ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final JsonNode configuration);

    /**
     * Creates the submitted training configuration from a JSON string.
     *
     * @param user          The user requesting the configuration.
     * @param project       The ID of the configuration's project.
     * @param label         The configuration label.
     * @param configuration The configuration to be created.
     *
     * @return The newly created Clara training configuration.
     */
    @Nonnull
    ClaraTrainconfig createTrainingConfiguration(final UserI user, final String project, final String label, final String configuration);

    /**
     * Gets the IDs and labels of the training configurations associated with the indicated project.
     *
     * @param user    The user requesting the configurations.
     * @param project The ID of the project for which you want to retrieve the Clara training configurations.
     *
     * @return The IDs and labels for the Clara training configuration for the indicated project.
     */
    @Nonnull
    Map<String, String> retrieveTrainingConfigurations(final UserI user, final String project) throws NotFoundException;

    /**
     * Gets the training configuration associated with the indicated project with the specified ID or
     * label within the project.
     *
     * @param user     The user requesting the configuration.
     * @param configId The ID of the configuration object.
     *
     * @return The Clara training configuration with the indicated ID, null if not found.
     */
    @Nonnull
    ClaraTrainconfig retrieveTrainingConfiguration(final UserI user, final String configId) throws NotFoundException;

    /**
     * Gets the training configuration associated with the indicated project with the specified ID or
     * label within the project.
     *
     * @param user      The user requesting the configuration.
     * @param project   The ID of the project for which you want to retrieve the Clara training configuration.
     * @param idOrLabel The ID or name within the project of the configuration object.
     *
     * @return The Clara training configuration for the indicated project and type, null if not found.
     */
    @Nonnull
    ClaraTrainconfig retrieveTrainingConfiguration(final UserI user, final String project, final String idOrLabel) throws NotFoundException;

    /**
     * Updates the submitted training configuration in the indicated project.
     *
     * @param user          The user requesting the configuration.
     * @param configuration The configuration to be created.
     *
     * @return The newly created Clara training configuration.
     */
    @Nonnull
    ClaraTrainconfig updateClaraTrainingConfiguration(final UserI user, final ClaraTrainconfig configuration) throws NotFoundException;

    /**
     * Updates the indicated training configuration.
     *
     * @param user          The user requesting the configuration.
     * @param configId      The ID of the configuration object.
     * @param configuration The configuration to be created.
     *
     * @return The newly created Clara training configuration.
     */
    @Nonnull
    ClaraTrainconfig updateClaraTrainingConfiguration(final UserI user, final String configId, final JsonNode configuration) throws NotFoundException;

    /**
     * Updates the indicated training configuration in the indicated project.
     *
     * @param user          The user requesting the configuration.
     * @param project       The ID of the project for which you want to retrieve the Clara training configuration.
     * @param idOrLabel     The ID or name within the project of the configuration object.
     * @param configuration The configuration to be created.
     *
     * @return The newly created Clara training configuration.
     */
    @Nonnull
    ClaraTrainconfig updateClaraTrainingConfiguration(final UserI user, final String project, final String idOrLabel, final JsonNode configuration) throws NotFoundException;

    /**
     * Deletes the indicated training configuration.
     *
     * @param user     The user requesting the configuration.
     * @param configId The ID of the configuration object.
     */
    void deleteTrainingConfiguration(final UserI user, final String configId) throws NotFoundException;

    /**
     * Deletes the indicated training configuration in the indicated project.
     *
     * @param user      The user requesting the configuration.
     * @param project   The ID of the project for which you want to retrieve the Clara training configuration.
     * @param idOrLabel The ID or name within the project of the configuration object.
     */
    void deleteTrainingConfiguration(final UserI user, final String project, final String idOrLabel) throws NotFoundException;
}
