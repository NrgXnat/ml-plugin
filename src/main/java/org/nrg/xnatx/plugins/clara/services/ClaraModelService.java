/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.services.ClaraModelService
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services;

import java.util.Map;
import javax.annotation.Nonnull;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xft.security.UserI;
import org.springframework.core.io.InputStreamSource;

public interface ClaraModelService {
    /**
     * Creates the submitted model.
     *
     * @param user  The user requesting the model.
     * @param model The model to be created.
     *
     * @return The newly created Clara model.
     */
    @Nonnull
    ClaraModel createClaraModel(final UserI user, final ClaraModel model);

    /**
     * Creates the submitted model from JSON.
     *
     * @param user    The user requesting the model.
     * @param project The ID of the model's project.
     * @param label   The model label.
     *
     * @return The newly created Clara model.
     */
    @Nonnull
    ClaraModel createClaraModel(final UserI user, final String project, final String label);

    /**
     * Creates the submitted model.
     *
     * @param user       The user requesting the model.
     * @param model      The model to be created.
     * @param references One or more readable sources indicating the data to add to the model.
     *
     * @return The newly created Clara model.
     */
    @Nonnull
    ClaraModel createClaraModel(final UserI user, final ClaraModel model, final Map<String, ? extends InputStreamSource> references);

    /**
     * Creates the submitted model from JSON.
     *
     * @param user       The user requesting the model.
     * @param project    The ID of the model's project.
     * @param label      The model label.
     * @param references One or more readable sources indicating the data to add to the model.
     *
     * @return The newly created Clara model.
     */
    @Nonnull
    ClaraModel createClaraModel(final UserI user, final String project, final String label, final Map<String, ? extends InputStreamSource> references);

    /**
     * Gets the IDs and labels of the models associated with the indicated project.
     *
     * @param user    The user requesting the models.
     * @param project The ID of the project for which you want to retrieve the Clara models.
     *
     * @return The IDs and labels for the Clara model for the indicated project.
     */
    @Nonnull
    Map<String, String> retrieveClaraModels(final UserI user, final String project) throws NotFoundException, InsufficientPrivilegesException;

    /**
     * Gets the model associated with the indicated project with the specified ID or
     * label within the project.
     *
     * @param user    The user requesting the model.
     * @param modelId The ID of the model object.
     *
     * @return The Clara model with the indicated ID, null if not found.
     */
    @Nonnull
    ClaraModel retrieveClaraModel(final UserI user, final String modelId) throws NotFoundException;

    /**
     * Gets the model associated with the indicated project with the specified ID or
     * label within the project.
     *
     * @param user      The user requesting the model.
     * @param project   The ID of the project for which you want to retrieve the Clara model.
     * @param idOrLabel The ID or name within the project of the model object.
     *
     * @return The Clara model for the indicated project and type, null if not found.
     */
    @Nonnull
    ClaraModel retrieveClaraModel(final UserI user, final String project, final String idOrLabel) throws NotFoundException;

    /**
     * Updates the submitted model in the indicated project.
     *
     * @param user  The user requesting the model.
     * @param model The model to be updated.
     *
     * @return The updated Clara model.
     */
    @Nonnull
    ClaraModel updateClaraModel(final UserI user, final ClaraModel model) throws NotFoundException;

    /**
     * Updates the submitted model.
     *
     * @param user       The user requesting the model.
     * @param model      The model to be updated.
     * @param references One or more readable sources indicating the data to add to the model.
     *
     * @return The updated Clara model.
     */
    @Nonnull
    ClaraModel updateClaraModel(final UserI user, final ClaraModel model, final Map<String, ? extends InputStreamSource> references);

    /**
     * Updates the submitted model from JSON.
     *
     * @param user       The user requesting the model.
     * @param modelId    The ID of the model object.
     * @param references One or more readable sources indicating the data to add to the model.
     *
     * @return The updated Clara model.
     */
    @Nonnull
    ClaraModel updateClaraModel(final UserI user, final String modelId, final Map<String, ? extends InputStreamSource> references) throws NotFoundException;

    /**
     * Updates the submitted model from JSON.
     *
     * @param user       The user requesting the model.
     * @param project    The ID of the model's project.
     * @param label      The model label.
     * @param references One or more readable sources indicating the data to add to the model.
     *
     * @return The updated Clara model.
     */
    @Nonnull
    ClaraModel updateClaraModel(final UserI user, final String project, final String label, final Map<String, ? extends InputStreamSource> references) throws NotFoundException;

    /**
     * Deletes the indicated model.
     *
     * @param user    The user requesting the model.
     * @param modelId The ID of the model object.
     */
    void deleteClaraModel(final UserI user, final String modelId) throws NotFoundException;

    /**
     * Deletes the indicated model in the indicated project.
     *
     * @param user      The user requesting the model.
     * @param project   The ID of the project for which you want to retrieve the Clara model.
     * @param idOrLabel The ID or name within the project of the model object.
     */
    void deleteClaraModel(final UserI user, final String project, final String idOrLabel) throws NotFoundException;
}
