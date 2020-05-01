/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.ClaraProcessingService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.exceptions.ResourceAlreadyExistsException;
import org.nrg.xdat.model.ClaraModelI;
import org.nrg.xdat.model.ClaraTrainconfigI;
import org.nrg.xdat.model.SetsCollectionI;
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.om.ClaraTrainsession;
import org.nrg.xdat.om.SetsCollection;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.models.LaunchTrainingRequestData;

@SuppressWarnings("unused")
public interface ClaraProcessingService {
    /**
     * Launches a session of the specified {@link ClaraTrainconfig training configuration}.
     *
     * @param user        The user requesting the training session launch.
     * @param launchModel Contains info required to launch training session.
     *
     * @return The newly created training session object.
     */
    @Nonnull
    ClaraTrainsession launchTrainingSession(final UserI user, final LaunchTrainingRequestData launchModel) throws NotFoundException, ResourceAlreadyExistsException, DataFormatException;

    /**
     * Creates and launches a training session with the specified {@link ClaraModel model}, {@link ClaraTrainconfig training
     * configuration}, and {@link SetsCollection dataset}.
     *
     * @param user          The user requesting the training session launch.
     * @param processingId  The ID for the processing entry to handle the training session.
     * @param label         A label for this particular training session.
     * @param model         The model to use with the launch.
     * @param configuration The configuration to use with the launch.
     * @param collection    The dataset to use with the launch.
     * @param parameters    The parameters for the training session.
     *
     * @return The newly created training session object.
     */
    @Nonnull
    ClaraTrainsession launchTrainingSession(final UserI user, final String processingId, final String label, final ClaraModelI model, final ClaraTrainconfigI configuration, final SetsCollection collection, final Map<String, String> parameters) throws ResourceAlreadyExistsException, DataFormatException;

    /**
     * Creates and launches a training session with the specified {@link ClaraModel model}, {@link ClaraTrainconfig training
     * configuration}, and {@link SetsCollection dataset}.
     *
     * @param user            The user requesting the training session launch.
     * @param processingId    The ID for the processing entry to handle the training session.
     * @param label           A label for this particular training session.
     * @param modelId         The ID of the model to use with the launch.
     * @param configurationId The ID of the configuration to use with the launch.
     * @param collectionId    The ID of the dataset to use with the launch.
     * @param parameters      The parameters for the training session.
     *
     * @return The newly created training session object.
     */
    @Nonnull
    ClaraTrainsession launchTrainingSession(final UserI user, final String processingId, final String label, final String modelId, final String configurationId, final String collectionId, final Map<String, String> parameters) throws NotFoundException, ResourceAlreadyExistsException;

    /**
     * Creates and launches a training session with the specified {@link ClaraModel model}, {@link ClaraTrainconfig training
     * configuration}, and {@link SetsCollection dataset}. The newly created training session is labeled with an auto-generated
     * label based on the IDs of the model, configuration, and the timestamp of the training session launch.
     *
     * @param user            The user requesting the training session launch.
     * @param processingId    The ID for the processing entry to handle the training session.
     * @param modelId         The ID of the model to use with the launch.
     * @param configurationId The ID of the configuration to use with the launch.
     * @param collectionId    The ID of the dataset to use with the launch.
     * @param parameters      The parameters for the training session.
     *
     * @return The newly created training session object.
     */
    @Nonnull
    ClaraTrainsession launchTrainingSession(final UserI user, final String processingId, final String modelId, final String configurationId, final String collectionId, final Map<String, String> parameters) throws NotFoundException, ResourceAlreadyExistsException;

    /**
     * Queues the training session for execution.
     *
     * @param user      The user requesting training session execution.
     * @param sessionId The ID of the training session object to be queued.
     *
     * @return The updated training session object.
     */
    ClaraTrainsession queueTrainingSession(final UserI user, final String sessionId) throws NotFoundException, DataFormatException;

    /**
     * Queues the training session for execution.
     *
     * @param user      The user requesting training session execution.
     * @param project   The ID of the project containing the training session object to be queued.
     * @param idOrLabel The ID or label of the training session within the specified project.
     *
     * @return The updated training session object.
     */
    ClaraTrainsession queueTrainingSession(final UserI user, final String project, final String idOrLabel) throws NotFoundException, DataFormatException;

    /**
     * Queues the training session for execution.
     *
     * @param user    The user requesting training session execution.
     * @param session The training session object to be queued.
     *
     * @return The updated training session object.
     */
    ClaraTrainsession queueTrainingSession(final UserI user, final ClaraTrainsession session) throws DataFormatException;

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
     * Gets the status of the training session indicated by the ID.
     *
     * @param user      The user requesting the training session status.
     * @param project   The ID of the project containing the training session object.
     * @param idOrLabel The ID or label of the training session within the specified project.
     *
     * @return The status of the specified training session.
     */
    @Nonnull
    String getSessionStatus(final UserI user, final String project, final String idOrLabel) throws NotFoundException;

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
    String setSessionStatus(final UserI user, final String sessionId, final String status) throws NotFoundException, DataFormatException;

    /**
     * Sets the status of the training session indicated by the ID.
     *
     * @param user      The user updating the training session status.
     * @param project   The ID of the project containing the training session object.
     * @param idOrLabel The ID or label of the training session within the specified project.
     * @param status    The status to set for the training session.
     *
     * @return The status of the specified training session.
     */
    @Nonnull
    String setSessionStatus(final UserI user, final String project, final String idOrLabel, final String status) throws NotFoundException, DataFormatException;

    /**
     * Gets the annotation of the training session indicated by the ID.
     *
     * @param user      The user requesting the training session annotation.
     * @param sessionId The ID of the training session.
     *
     * @return The annotation of the specified training session.
     */
    @Nonnull
    String getSessionAnnotation(final UserI user, final String sessionId) throws NotFoundException;

    /**
     * Gets the annotation of the training session indicated by the ID.
     *
     * @param user      The user requesting the training session annotation.
     * @param project   The ID of the project containing the training session object.
     * @param idOrLabel The ID or label of the training session within the specified project.
     *
     * @return The annotation of the specified training session.
     */
    @Nonnull
    String getSessionAnnotation(final UserI user, final String project, final String idOrLabel) throws NotFoundException;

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

    /**
     * Updates the notes on the training session indicated by the ID.
     *
     * @param user      The user updating the training session notes.
     * @param project   The ID of the project containing the training session object.
     * @param idOrLabel The ID or label of the training session within the specified project.
     * @param notes     The notes to add to the training session.
     *
     * @return The status of the specified training session.
     */
    @Nonnull
    String annotateSession(final UserI user, final String project, final String idOrLabel, final String notes) throws NotFoundException;

    /**
     * Returns all training sessions in the specified project that match the specified status or statuses.
     *
     * @param user     The user requesting the sessions.
     * @param project  The ID of the project containing the training session objects.
     * @param statuses The status or statuses to search for.
     *
     * @return A map, organized by status, of the IDs of all sessions in the project with the specified status or statuses.
     */
    @Nonnull
    Map<String, Map<String, Map<String, String>>> findSessionsByStatus(final UserI user, final String project, final String... statuses) throws NotFoundException, InsufficientPrivilegesException;

    /**
     * Returns all training sessions in the specified project that match the specified status or statuses.
     *
     * @param user     The user requesting the sessions.
     * @param project  The ID of the project containing the training session objects.
     * @param statuses The status or statuses to search for.
     *
     * @return A map, organized by status, of the IDs of all sessions in the project with the specified status or statuses.
     */
    @Nonnull
    Map<String, Map<String, Map<String, String>>> findSessionsByStatus(final UserI user, final String project, final List<String> statuses) throws NotFoundException, InsufficientPrivilegesException;

    /**
     * Creates a new Clara training session.
     *
     * @param user    The user creating the training session.
     * @param session The training session object to be created.
     *
     * @return The newly created training session object.
     */
    @SuppressWarnings("unchecked")
    @Nonnull
    ClaraTrainsession createTrainingSession(final UserI user, final ClaraTrainsession session, final Consumer<ClaraTrainsession>... presaves) throws ResourceAlreadyExistsException, DataFormatException;

    /**
     * Creates a new Clara training session.
     *
     * @param user          The user creating the training session.
     * @param processingId  The ID for the processing entry to handle the training session.
     * @param label         The label for the training session.
     * @param model         The model to be trained.
     * @param configuration The training configuration to use.
     * @param collection    The dataset to use.
     * @param parameters    The parameters for the training session.
     *
     * @return The newly created training session object.
     */
    @SuppressWarnings("unchecked")
    @Nonnull
    ClaraTrainsession createTrainingSession(final UserI user, final String processingId, final String label, final ClaraModelI model, final ClaraTrainconfigI configuration, final SetsCollectionI collection, final Map<String, String> parameters, final Consumer<ClaraTrainsession>... presaves) throws ResourceAlreadyExistsException, DataFormatException;

    /**
     * Gets the project, ID, and label of all training sessions accessible to the user.
     *
     * @param user The user requesting the sessions.
     *
     * @return The project, ID, and label of all Clara training sessions accessible to the user.
     */
    @Nonnull
    Map<String, Map<String, String>> retrieveTrainingSessions(final UserI user);

    /**
     * Gets the IDs and labels of the training sessions associated with the indicated project.
     *
     * @param user    The user requesting the sessions.
     * @param project The ID of the project for which you want to retrieve the Clara training sessions.
     *
     * @return The IDs and labels for the Clara training session for the indicated project.
     */
    @Nonnull
    Map<String, Map<String, String>> retrieveTrainingSessions(final UserI user, final String project) throws NotFoundException, InsufficientPrivilegesException;

    /**
     * Retrieves an existing Clara training session.
     *
     * @param user      The user requesting the training session.
     * @param sessionId The ID of the training session object to be retrieved.
     *
     * @return The requested training session object.
     *
     * @throws NotFoundException When no training session exists with the specified ID.
     */
    @Nonnull
    ClaraTrainsession retrieveTrainingSession(final UserI user, final String sessionId) throws NotFoundException;

    /**
     * Retrieves an existing Clara training session.
     *
     * @param user      The user requesting the training session.
     * @param project   The ID of the project containing the training session object to be retrieved.
     * @param idOrLabel The ID or label of the training session within the specified project.
     *
     * @return The requested training session object.
     *
     * @throws NotFoundException When no training session exists with the specified ID or label in the project.
     */
    @Nonnull
    ClaraTrainsession retrieveTrainingSession(final UserI user, final String project, final String idOrLabel) throws NotFoundException;

    /**
     * Updates the submitted training session in the indicated project.
     *
     * @param user    The user requesting the configuration.
     * @param session The session to be updated.
     *
     * @return The updated Clara training session.
     */
    @Nonnull
    ClaraTrainsession updateTrainingSession(final UserI user, final ClaraTrainsession session) throws DataFormatException, NotFoundException;

    /**
     * Updates the submitted training session in the indicated project, including rendering and saving the training configuration
     * resources associated with the session.
     *
     * @param user       The user requesting the configuration.
     * @param session    The session to be updated.
     * @param parameters The parameters for updating training configuration resources.
     *
     * @return The updated Clara training session.
     */
    @Nonnull
    ClaraTrainsession updateTrainingSession(final UserI user, final ClaraTrainsession session, final Map<String, String> parameters) throws DataFormatException, NotFoundException;

    /**
     * Deletes an existing Clara training session.
     *
     * @param user      The user requesting the training session deletion.
     * @param sessionId The ID of the training session object to be deleted.
     *
     * @throws NotFoundException When no training session exists with the specified ID.
     */
    void deleteTrainingSession(final UserI user, final String sessionId) throws NotFoundException;

    /**
     * Deletes an existing Clara training session.
     *
     * @param user      The user requesting the training session deletion.
     * @param project   The ID of the project containing the training session object to be deleted.
     * @param idOrLabel The ID or label of the training session within the specified project.
     *
     * @throws NotFoundException When no training session exists with the specified ID or label in the project.
     */
    void deleteTrainingSession(final UserI user, final String project, final String idOrLabel) throws NotFoundException;
}
