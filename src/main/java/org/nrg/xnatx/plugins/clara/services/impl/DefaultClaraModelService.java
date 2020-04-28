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

import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.exceptions.InsufficientPrivilegesException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xdat.om.XnatResourcecatalog;
import org.nrg.xdat.services.cache.UserDataCache;
import org.nrg.xft.event.EventUtils;
import org.nrg.xft.security.UserI;
import org.nrg.xft.utils.SaveItemHelper;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
import org.nrg.xnatx.plugins.clara.services.ClaraModelService;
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
public class DefaultClaraModelService extends AbstractManagementService<ClaraModel> implements ClaraModelService {
    public DefaultClaraModelService(final SerializerService serializer, final UserDataCache cache, final NamedParameterJdbcTemplate template, final ClaraResources resources) {
        super(template, resources);
        _serializer = serializer;
        _cache = cache;
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel createClaraModel(final UserI user, final ClaraModel model) {
        model.setStatus(ClaraModel.STATUS_NEW);
        return saveExperiment(user, model);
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
    public ClaraModel createClaraModel(final UserI user, final ClaraModel model, final Map<String, ? extends InputStreamSource> references) {
        final ClaraModel          created = createClaraModel(user, model);
        final XnatResourcecatalog catalog = created.setModelData(user, references);
        log.info("Created new Clara model object {} along with model resources in catalog {}: {}", created.getId(), catalog.getUri(), StringUtils.join(references.keySet(), ", "));
        try {
            return retrieveClaraModel(user, created.getId());
        } catch (NotFoundException e) {
            throw new ClaraException(e, "Just created a new Clara model with ID " + created.getId() + " but now I'm getting not found. Weird.");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel createClaraModel(final UserI user, final String project, final String label, final Map<String, ? extends InputStreamSource> references) {
        return createClaraModel(user, populateNewClaraModel(user, project, label), references);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public Map<String, String> retrieveClaraModels(final UserI user, final String project) throws NotFoundException, InsufficientPrivilegesException {
        // TODO: No permissions checks here
        return getObjectsInProject(user, project);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel retrieveClaraModel(final UserI user, final String modelId) throws NotFoundException {
        return retrieveExperiment(user, modelId);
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
    @Nonnull
    @Override
    public ClaraModel updateClaraModel(final UserI user, final ClaraModel model, final Map<String, ? extends InputStreamSource> references) {
        final ClaraModel          updated = saveExperiment(user, model);
        final XnatResourcecatalog catalog = updated.setModelData(user, references);
        log.info("Updated Clara model object {} along with model resources in catalog {}: {}", updated.getId(), catalog.getUri(), StringUtils.join(references.keySet(), ", "));
        try {
            return retrieveClaraModel(user, updated.getId());
        } catch (NotFoundException e) {
            throw new ClaraException(e, "Just updated an existing Clara model with ID " + updated.getId() + " but now I'm getting not found. Weird.");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel updateClaraModel(final UserI user, final String modelId, final Map<String, ? extends InputStreamSource> references) throws NotFoundException {
        return updateClaraModel(user, retrieveExperiment(user, modelId), references);
    }

    /**
     * {@inheritDoc}
     */
    @Nonnull
    @Override
    public ClaraModel updateClaraModel(final UserI user, final String project, final String label, final Map<String, ? extends InputStreamSource> references) throws NotFoundException {
        return updateClaraModel(user, retrieveExperiment(user, resolveIdOrLabelInProject(project, label)), references);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteClaraModel(final UserI user, final String modelId) throws NotFoundException {
        deleteClaraModel(user, null, modelId);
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
    @Override
    protected ClaraModel retrieveClaraObject(final UserI user, final String id) throws NotFoundException {
        final ClaraModel claraModel = ClaraModel.getClaraModelsById(id, user, false);
        if (claraModel == null) {
            throw new NotFoundException("Could not find Clara model with ID " + id);
        }
        return claraModel;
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

    private final SerializerService _serializer;
    private final UserDataCache     _cache;
}
