/*
 * GENERATED FILE
 * Created on Mon Oct 21 21:40:20 CDT 2019
 *
 */

package org.nrg.xdat.om.base;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.Hashtable;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.om.XnatResourcecatalog;
import org.nrg.xdat.om.base.auto.AutoClaraModel;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;
import org.nrg.xnat.helpers.uri.UriParserUtils;
import org.nrg.xnat.services.archive.CatalogService;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.springframework.core.io.InputStreamSource;

/**
 * Override of generated implementation of this class to provide JSON conversion methods.
 **/
@SuppressWarnings("unused")
public abstract class BaseClaraModel extends AutoClaraModel {
    public static final String MODEL_FORMAT = "Clara Model";

    public BaseClaraModel(final ItemI item) {
        super(item);
        _catalogService = XDAT.getContextService().getBean(CatalogService.class);
    }

    public BaseClaraModel(final UserI user) {
        super(user);
        _catalogService = XDAT.getContextService().getBean(CatalogService.class);
    }

    /**
     * @deprecated Use {@link #BaseClaraModel(UserI user)).
     */
    @SuppressWarnings("DeprecatedIsStillUsed")
    @Deprecated
    public BaseClaraModel() {
        _catalogService = XDAT.getContextService().getBean(CatalogService.class);
    }

    public BaseClaraModel(final Hashtable properties, final UserI user) {
        super(properties, user);
        _catalogService = XDAT.getContextService().getBean(CatalogService.class);
    }

    /**
     * Gets the {@link XnatResourcecatalog resource catalog} for this model. If the catalog has not
     * yet been created (i.e. no actual model data is associated with this object, this returns
     * <b>null</b>. If you want to create a resource catalog if it doesn't yet exist, call the
     * method {@link #getModelResource(UserI)} instead.
     *
     * @return The resource catalog for this model, <b>null</b> if it doesn't have one.
     */
    @Nullable
    public XnatResourcecatalog getModelResource() {
        return getModelResource(null);
    }

    /**
     * Gets the resource catalog for this model. If the catalog has not yet been created, a new
     * catalog is created (<b>user</b> must have sufficient permissions) and returned.
     *
     * @return The resource catalog for this model.
     */
    @Nullable
    public XnatResourcecatalog getModelResource(final @Nullable UserI user) {
        return getResources_resource().stream().parallel()
                                      .filter(resource -> StringUtils.equals(XnatResourcecatalog.SCHEMA_ELEMENT_NAME, resource.getXSIType())
                                                          && StringUtils.equals(MODEL_FORMAT, ((XnatResourcecatalog) resource).getFormat())
                                                          && StringUtils.equals(getLabel(), resource.getLabel()))
                                      .map(resource -> (XnatResourcecatalog) resource)
                                      .findFirst()
                                      .orElseGet(resourceSupplier(user));
    }

    public Path getModelData() {
        // TODO: Rig up to return model resource data.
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
    public void setModelData(final UserI user, final InputStreamSource... references) throws ClaraException {
        setModelData(user, Arrays.asList(references));
    }

    /**
     * Adds the file or files indicated by the <b>paths</b> parameter to the resource catalog.
     *
     * @param user       The user adding data to the resource.
     * @param references One or more URIs indicating the data to add to the resource.
     *
     * @throws ClaraException When an error occurs.
     */
    public void setModelData(final UserI user, final Collection<InputStreamSource> references) throws ClaraException {
        final XnatResourcecatalog resource = getModelResource(user);
        if (resource == null) {
            if (user != null) {
                throw new ClaraException(user, "Could not retrieve or create a resource for the Clara model " + getLabel() + " in project " + getProject());
            } else {
                throw new ClaraException("Could not retrieve or create a resource for the Clara model " + getLabel() + " in project " + getProject());
            }
        }
        try {
            _catalogService.insertResourceStreams(user, resource, references);
        } catch (ClaraException e) {
            throw e;
        } catch (Exception e) {
            throw new ClaraException(user, e, "Got an exception trying to insert resources into the Clara model resource " + resource.getLabel() + " in project " + getProject());
        }
    }

    private Supplier<XnatResourcecatalog> resourceSupplier(final UserI user) {
        return () -> createCatalog(user);
    }

    /**
     * This method exists just to wrap the exception handling away from the lambda in {@link #resourceSupplier(UserI)}.
     *
     * @param user The user creating the catalog.
     *
     * @return A new resource catalog for the specified model.
     */
    @Nullable
    private XnatResourcecatalog createCatalog(final @Nullable UserI user) {
        if (user == null) {
            return null;
        }

        final String uri = UriParserUtils.getArchiveUri(getProjectData());
        try {
            final String modelName = getLabel();
            return _catalogService.createAndInsertResourceCatalog(user, uri, modelName, "Creating resource catalog for Clara model \"" + modelName + "\" in project " + getProject(), MODEL_FORMAT, null);
        } catch (Exception e) {
            throw new ClaraException(user, e, "An error occurred trying to create a catalog for archive location " + uri);
        }
    }

    private final CatalogService _catalogService;
}
