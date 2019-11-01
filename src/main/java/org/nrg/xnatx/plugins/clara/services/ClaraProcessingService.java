/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.ClaraProcessingService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services;

import java.util.Map;
import javax.annotation.Nonnull;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xdat.model.ClaraModelI;
import org.nrg.xdat.model.ClaraTrainconfigI;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.om.ClaraTrainsession;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.collection.entities.DataCollection;

public interface ClaraProcessingService {
    /**
     * Launches a session of the specified {@link ClaraTrainconfig training configuration}.
     *
     * @param user          The user requesting the training session launch.
     * @param label         A label for this particular training session.
     * @param model         The model to use with the launch.
     * @param configuration The configuration to use with the launch.
     * @param collection    The collection to use with the launch.
     * @param parameters    The parameters for the training session.
     *
     * @return The newly created training session object.
     */
    @Nonnull
    ClaraTrainsession launchTrainingSession(final UserI user, final String label, final ClaraModelI model, final ClaraTrainconfigI configuration, final DataCollection collection, final Map<String, String> parameters) throws ResourceAlreadyExistsException;

    /**
     * Launches a session of the specified {@link ClaraTrainconfig training configuration}. The
     * newly created training session is labeled with an auto-generated label based on the IDs of
     * the model, configuration, data collection, and the timestamp of the training session launch.
     *
     * @param user          The user requesting the training session launch.
     * @param model         The model to use with the launch.
     * @param configuration The configuration to use with the launch.
     * @param collection    The collection to use with the launch.
     * @param parameters    The parameters for the training session.
     *
     * @return The newly created training session object.
     */
    @Nonnull
    ClaraTrainsession launchTrainingSession(final UserI user, final ClaraModelI model, final ClaraTrainconfigI configuration, final DataCollection collection, final Map<String, String> parameters) throws ResourceAlreadyExistsException;

    /**
     * Launches a session of the specified {@link ClaraTrainconfig training configuration}.
     *
     * @param user            The user requesting the training session launch.
     * @param label           A label for this particular training session.
     * @param modelId         The ID of the model to use with the launch.
     * @param configurationId The ID of the configuration to use with the launch.
     * @param collectionId    The ID of the collection to use with the launch.
     * @param parameters      The parameters for the training session.
     *
     * @return The newly created training session object.
     */
    @Nonnull
    ClaraTrainsession launchTrainingSession(final UserI user, final String label, final String modelId, final String configurationId, final long collectionId, final Map<String, String> parameters) throws NotFoundException, ResourceAlreadyExistsException;

    /**
     * Launches a session of the specified {@link ClaraTrainconfig training configuration}.  The
     * newly created training session is labeled with an auto-generated label based on the IDs of
     * the model, configuration, data collection, and the timestamp of the training session launch.
     *
     * @param user            The user requesting the training session launch.
     * @param modelId         The ID of the model to use with the launch.
     * @param configurationId The ID of the configuration to use with the launch.
     * @param collectionId    The ID of the collection to use with the launch.
     * @param parameters      The parameters for the training session.
     *
     * @return The newly created training session object.
     */
    @Nonnull
    ClaraTrainsession launchTrainingSession(final UserI user, final String modelId, final String configurationId, final long collectionId, final Map<String, String> parameters) throws NotFoundException, ResourceAlreadyExistsException;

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

    /**
     * Sets the status of the training session indicated by the ID.
     *
     * @param user      The user updating the training session status.
     * @param sessionId The ID of the training session.
     * @param status    The status to set for the training session.
     *
     * @return The status of the specified training session.
     */
    @Nonnull
    String setSessionStatus(final UserI user, final String sessionId, final String status) throws NotFoundException;

    /**
     * Updates the notes on the training session indicated by the ID.
     *
     * @param user      The user updating the training session notes.
     * @param sessionId The ID of the training session.
     * @param notes     The notes to add to the training session.
     *
     * @return The status of the specified training session.
     */
    @Nonnull
    String annotateSession(final UserI user, final String sessionId, final String notes) throws NotFoundException;
}
