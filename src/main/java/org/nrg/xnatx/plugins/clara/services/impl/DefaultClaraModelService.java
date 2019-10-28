/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.impl.DefaultClaraManagementService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services.impl;

import static lombok.AccessLevel.PRIVATE;

import java.util.Collection;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.action.ClientException;
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xft.event.EventUtils;
import org.nrg.xft.security.UserI;
import org.nrg.xft.utils.SaveItemHelper;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
import org.nrg.xnatx.plugins.clara.services.ClaraModelService;
import org.nrg.xnatx.plugins.clara.services.ClaraProcessingService;
import org.restlet.data.Status;
import org.springframework.core.io.InputStreamSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Manages Clara data objects and operations.
 */
@Service
@Getter(PRIVATE)
@Accessors(prefix = "_")
@Slf4j
public class DefaultClaraModelService extends AbstractManagementService implements ClaraModelService {
    public DefaultClaraModelService(final ClaraProcessingService service, final SerializerService serializer, final NamedParameterJdbcTemplate template, final ClaraResources resources) {
        super(template, resources, ClaraModel.SCHEMA_ELEMENT_NAME);
        _service = service;
        _serializer = serializer;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel createClaraModel(final UserI user, final ClaraModel model) {
        try {
            if (StringUtils.isBlank(model.getId())) {
                model.setId(getNewExperimentId());
            }
            final String modelId = model.getId();
            SaveItemHelper.authorizedSave(model, user, false, false, false, true, EventUtils.DEFAULT_EVENT(user, "Created new Clara model for project " + model.getProject()));
            return retrieveClaraModel(user, modelId);
        } catch (ClientException e) {
            final ClaraException exception;
            if (e.getStatus() == Status.CLIENT_ERROR_CONFLICT) {
                exception = new ClaraException(user, "The model you're trying to save conflicts with an existing model definition: " + e.getMessage());
            } else {
                exception = new ClaraException(user, e, "A client error occurred trying to save a new Clara model");
            }
            exception.setParameter("status", e.getStatus());
            throw exception;
        } catch (Exception e) {
            throw new ClaraException(user, e, "An error occurred trying to save a new Clara model");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel createClaraModel(final UserI user, final String project, final String label) {
        return createClaraModel(user, populateNewClaraModel(user, project, label));
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel createClaraModel(final UserI user, final ClaraModel model, final Collection<InputStreamSource> references) {
        final ClaraModel claraModel = createClaraModel(user, model);
        claraModel.setModelData(user, references);
        return claraModel;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel createClaraModel(final UserI user, final String project, final String label, final Collection<InputStreamSource> references) {
        return createClaraModel(user, populateNewClaraModel(user, project, label), references);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, String> retrieveClaraModels(final UserI user, final String project) {
        // TODO: No permissions checks here
        return getObjectsInProject(project);
    }

    @Nonnull
    @Override
    public ClaraModel retrieveClaraModel(final UserI user, final String configId) throws NotFoundException {
        final ClaraModel claraTrainconfig = ClaraModel.getClaraModelsById(configId, user, false);
        if (claraTrainconfig == null) {
            throw new NotFoundException("Could not find Clara model with ID " + configId);
        }
        return claraTrainconfig;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel retrieveClaraModel(@Nonnull final UserI user, @Nullable final String project, @Nonnull final String idOrLabel) throws NotFoundException {
        return retrieveClaraModel(user, resolveIdOrLabelInProject(project, idOrLabel));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public ClaraModel updateClaraModel(final UserI user, final ClaraModel model) {
        // This looks weird, but there's really little difference between create and update operations.
        return createClaraModel(user, model);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteClaraModel(final UserI user, final String configId) throws NotFoundException {
        deleteClaraModel(user, null, configId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteClaraModel(final UserI user, final String project, final String idOrLabel) throws NotFoundException {
        final ClaraModel config = retrieveClaraModel(user, project, idOrLabel);
        try {
            SaveItemHelper.authorizedDelete(config.getItem(), user, EventUtils.DEFAULT_EVENT(user, "Deleted Clara model for project " + project));
        } catch (Exception e) {
            throw new ClaraException(user, e, getMessage("error.unknown", user.getUsername() + " deleting Clara model " + idOrLabel + " in project " + project));
        }
    }

    @Nonnull
    private ClaraModel populateNewClaraModel(final UserI user, final String project, final String label) {
        final ClaraModel model = new ClaraModel();
        model.setId(getNewExperimentId());
        model.setUser(user);
        model.setProject(project);
        model.setLabel(label);
        return model;
    }

    private final ClaraProcessingService _service;
    private final SerializerService      _serializer;
}
