/*
 * xnatx-clara: org.nrg.xdat.om.base.BaseClaraTrainconfig
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xdat.om.base;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xdat.model.ClaraParameterizedconfigI;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xdat.om.base.auto.AutoClaraTrainconfig;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;

/**
 * Override of generated implementation of this class to provide JSON conversion methods.
 **/
@Slf4j
@SuppressWarnings({"DeprecatedIsStillUsed", "unused"})
public abstract class BaseClaraTrainconfig extends AutoClaraTrainconfig {
    public BaseClaraTrainconfig(final ItemI item) {
        super(item);
    }

    public BaseClaraTrainconfig(final UserI user) {
        super(user);
    }

    public BaseClaraTrainconfig(final Hashtable properties, final UserI user) {
        super(properties, user);
    }

    /**
     * @deprecated Use {@link #BaseClaraTrainconfig(UserI)}.
     */
    @Deprecated
    public BaseClaraTrainconfig() {
    }

    public void setDataset(final String template, final List<String> parameterizable) {
        final ClaraParameterizedconfig configuration = new ClaraParameterizedconfig();
        configuration.setTemplate(template);
        configuration.setParameterPaths(parameterizable);
        try {
            setDataset((ClaraParameterizedconfigI) configuration);
        } catch (Exception e) {
            throw new ClaraException(e);
        }
    }

    public void setDatasetFromJson(final JsonNode node) {
        final ClaraParameterizedconfig configuration = ObjectUtils.defaultIfNull(getConfiguration(), new ClaraParameterizedconfig());
        configuration.setFromJson(node);
        try {
            setDataset((ClaraParameterizedconfigI) configuration);
        } catch (Exception e) {
            throw new ClaraException(e);
        }
    }
}
