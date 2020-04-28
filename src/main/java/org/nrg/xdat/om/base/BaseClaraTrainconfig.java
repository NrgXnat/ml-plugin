/*
 * xnatx-clara: org.nrg.xdat.om.base.BaseClaraTrainconfig
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xdat.om.base;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Hashtable;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.model.ClaraParameterizedconfigI;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xdat.om.SetsCollection;
import org.nrg.xdat.om.base.auto.AutoClaraTrainconfig;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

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

    public static boolean validateTrainconfigId(final String trainconfigId) {
        return XDAT.getNamedParameterJdbcTemplate().queryForObject(QUERY_VERIFY_TRAINCONFIG_ID, new MapSqlParameterSource("trainconfigId", trainconfigId), Boolean.class);
    }

    public void preSave() throws Exception {
        super.preSave();
        final String collectionId = getCollectionId();
        if (StringUtils.isNotBlank(collectionId) && !SetsCollection.validateCollectionId(collectionId)) {
            throw new DataFormatException("Training configurations must be saved with either a valid collection ID or a blank value for that field: " + collectionId + " is neither blank nor a valid collection ID");
        }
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

    private static final String QUERY_VERIFY_TRAINCONFIG_ID = "SELECT EXISTS(SELECT x.id FROM clara_trainconfig s LEFT JOIN xnat_experimentdata x ON s.id = x.id WHERE s.id = :trainconfigId)";
}
