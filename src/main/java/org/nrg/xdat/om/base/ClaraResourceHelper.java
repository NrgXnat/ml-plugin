/*
 * xnatx-clara: org.nrg.xdat.om.base.ClaraResourceHelper
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xdat.om.base;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.model.XnatAbstractresourceI;
import org.nrg.xdat.model.XnatExperimentdataI;
import org.nrg.xdat.om.XnatResourcecatalog;
import org.nrg.xft.security.UserI;
import org.nrg.xnat.helpers.uri.UriParserUtils;
import org.nrg.xnat.services.archive.CatalogService;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.springframework.core.io.InputStreamSource;

public class ClaraResourceHelper<T extends XnatExperimentdataI> {
    public ClaraResourceHelper(final T experiment, final String format) {
        _catalogService = XDAT.getContextService().getBean(CatalogService.class);
        _experiment = experiment;
        _format = format;
    }

    /**
     * Gets the {@link XnatResourcecatalog resource catalog} for this data object. If the catalog
     * has not yet been created (i.e. no actual data is associated with this object, this returns
     * <b>null</b>. If you want to create a resource catalog if it doesn't yet exist, call the
     * method {@link #getClaraResource(UserI)} instead.
     *
     * @return The resource catalog for this object, <b>null</b> if it doesn't have one.
     */
    @SuppressWarnings("unused")
    @Nullable
    public XnatResourcecatalog getClaraResource() {
        return getClaraResource(null);
    }

    /**
     * Gets the resource catalog for this object. If the catalog has not yet been created, a new
     * catalog is created (<b>user</b> must have sufficient permissions) and returned.
     *
     * @return The resource catalog for this object.
     */
    @Nullable
    public XnatResourcecatalog getClaraResource(final @Nullable UserI user) {
        return getResources().stream().parallel()
                             .filter(resource -> StringUtils.equals(XnatResourcecatalog.SCHEMA_ELEMENT_NAME, resource.getXSIType())
                                                 && StringUtils.equals(_format, ((XnatResourcecatalog) resource).getFormat())
                                                 && StringUtils.equals(getLabel(), resource.getLabel()))
                             .map(resource -> (XnatResourcecatalog) resource)
                             .findFirst()
                             .orElseGet(resourceSupplier(user));
    }

    public Path getClaraResourceData() {
        // TODO: Rig up to return object resource data.
        return null;
    }

    /**
     * Adds the file or files indicated by the <b>paths</b> parameter to the resource catalog.
     *
     * @param user       The user adding data to the resource.
     * @param references One or more URIs indicating the data to add to the resource.
     *
     * @throws ClaraException When an error occurs.
     */
    public void setClaraResourceData(final UserI user, final InputStreamSource... references) throws ClaraException {
        setClaraResourceData(user, Arrays.asList(references));
    }

    /**
     * Adds the file or files indicated by the <b>paths</b> parameter to the resource catalog.
     *
     * @param user       The user adding data to the resource.
     * @param references One or more URIs indicating the data to add to the resource.
     *
     * @throws ClaraException When an error occurs.
     */
    public void setClaraResourceData(final UserI user, final Collection<InputStreamSource> references) throws ClaraException {
        final XnatResourcecatalog resource = getClaraResource(user);
        if (resource == null) {
            if (user != null) {
                throw new ClaraException(user, "Could not retrieve or create a resource for the Clara data object " + getLabel() + " in project " + getProject());
            } else {
                throw new ClaraException("Could not retrieve or create a resource for the Clara data object " + getLabel() + " in project " + getProject());
            }
        }
        try {
            _catalogService.insertResourceStreams(user, resource, references);
        } catch (ClaraException e) {
            throw e;
        } catch (Exception e) {
            throw new ClaraException(user, e, "Got an exception trying to insert resources into the Clara data object resource " + resource.getLabel() + " in project " + getProject());
        }
    }

    private List<XnatAbstractresourceI> getResources() {
        return _experiment.getResources_resource();
    }

    private String getLabel() {
        return _experiment.getLabel();
    }

    private String getProject() {
        return _experiment.getProject();
    }

    private Supplier<XnatResourcecatalog> resourceSupplier(final UserI user) {
        return () -> createCatalog(user);
    }

    /**
     * This method exists just to wrap the exception handling away from the lambda in {@link #resourceSupplier(UserI)}.
     *
     * @param user The user creating the catalog.
     *
     * @return A new resource catalog for the specified object.
     */
    @Nullable
    private XnatResourcecatalog createCatalog(final @Nullable UserI user) {
        if (user == null) {
            return null;
        }

        final String uri = UriParserUtils.getArchiveUri(_experiment);
        try {
            final String objectName = getLabel();
            return _catalogService.createAndInsertResourceCatalog(user, uri, objectName, "Creating resource catalog for Clara data object \"" + objectName + "\" in project " + getProject(), _format, null);
        } catch (Exception e) {
            throw new ClaraException(user, e, "An error occurred trying to create a catalog for archive location " + uri);
        }
    }

    private final CatalogService _catalogService;
    private final String         _format;
    private final T              _experiment;
}
