/*
 * Machine Learning Plugin: org.nrg.xdat.om.base.BaseClaraAbstractclaraconfig
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

/*
 * GENERATED FILE
 * Created on Mon Oct 21 21:40:20 CDT 2019
 *
 */

package org.nrg.xdat.om.base;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Hashtable;
import java.util.List;
import org.apache.commons.lang3.ObjectUtils;
import org.nrg.xdat.model.ClaraParameterizedconfigI;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xdat.om.base.auto.AutoClaraAbstractclaraconfig;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;

/**
 * Override of generated implementation of this class to provide JSON conversion methods.
 **/
public abstract class BaseClaraAbstractclaraconfig extends AutoClaraAbstractclaraconfig {
    public BaseClaraAbstractclaraconfig(final ItemI item) {
        super(item);
    }

    public BaseClaraAbstractclaraconfig(final UserI user) {
        super(user);
    }

    /**
     * @deprecated Use {@link #BaseClaraAbstractclaraconfig(UserI user)}.
     */
    @SuppressWarnings("DeprecatedIsStillUsed")
    @Deprecated
    public BaseClaraAbstractclaraconfig() {
    }

    public BaseClaraAbstractclaraconfig(final Hashtable properties, final UserI user) {
        super(properties, user);
    }

    public void setConfiguration(final String template, final List<String> parameterizable) {
        final ClaraParameterizedconfig configuration = new ClaraParameterizedconfig();
        configuration.setTemplate(template);
        configuration.setParameterPaths(parameterizable);
        try {
            setConfiguration((ClaraParameterizedconfigI) configuration);
        } catch (Exception e) {
            throw new ClaraException(e);
        }
    }

    @SuppressWarnings("unused")
    public void setConfigurationFromJson(final JsonNode node) {
        final ClaraParameterizedconfig configuration = ObjectUtils.defaultIfNull(getConfiguration(), new ClaraParameterizedconfig());
        configuration.setFromJson(node);
        try {
            setConfiguration((ClaraParameterizedconfigI) configuration);
        } catch (Exception e) {
            throw new ClaraException(e);
        }
    }
}
