/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.rest.AbstractClaraRestController
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.rest;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xapi.rest.AbstractXapiRestController;
import org.nrg.xdat.om.XnatExperimentdata;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@Getter(AccessLevel.PROTECTED)
@Accessors(prefix = "_")
public class AbstractClaraRestController extends AbstractXapiRestController {
    protected AbstractClaraRestController(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final NamedParameterJdbcTemplate template) {
        super(userManagementService, roleHolder);
        _template = template;
    }

    protected void validateExperiment(final String experimentId, final String xsiType) throws NotFoundException {
        if (!_template.queryForObject(QUERY_EXPERIMENT_BY_ID_AND_XSI_TYPE_EXISTS, new MapSqlParameterSource("experimentId", experimentId).addValue("xsiType", xsiType), Boolean.class)) {
            throw new NotFoundException("The experiment you're trying to change is " + experimentId + " of type " + xsiType + " but that doesn't exist.");
        }
    }

    protected void validateExperiment(final String experimentId, final XnatExperimentdata experiment) throws DataFormatException {
        if (!StringUtils.equals(experimentId, experiment.getId())) {
            throw new DataFormatException("The experiment you're trying to change is " + experimentId + " but that doesn't match the submitted object.");
        }
    }

    protected void validateExperiment(final String projectId, final String idOrLabel, final String xsiType) throws NotFoundException {
        if (!_template.queryForObject(QUERY_EXPERIMENT_BY_PROJECT_ID_OR_LABEL_AND_XSI_TYPE_EXISTS, new MapSqlParameterSource("projectId", projectId).addValue("idOrLabel", idOrLabel).addValue("xsiType", xsiType), Boolean.class)) {
            throw new NotFoundException("The experiment you're trying to change is ID or label " + idOrLabel + " of type " + xsiType + " in project " + projectId + " but that doesn't exist.");
        }
    }

    protected void validateExperiment(final String projectId, final String idOrLabel, final XnatExperimentdata experiment) throws DataFormatException {
        if (StringUtils.equalsAny(idOrLabel, experiment.getId(), experiment.getLabel()) && StringUtils.equals(projectId, experiment.getProject())) {
            return;
        }
        if (experiment.getSharing_share().stream().noneMatch(share -> StringUtils.equals(projectId, share.getProject()) && StringUtils.equals(idOrLabel, share.getLabel()))) {
            throw new DataFormatException("The configuration you're trying to change is " + idOrLabel + " in the project " + projectId + " but that doesn't match the submitted configuration.");
        }
    }

    private static final String QUERY_EXPERIMENT_BY_ID_AND_XSI_TYPE                         = "SELECT x.id FROM xnat_experimentdata x LEFT JOIN xdat_meta_element m ON x.extension = m.xdat_meta_element_id WHERE x.id = :experimentId AND m.element_name = :xsiType";
    private static final String QUERY_EXPERIMENT_BY_ID_AND_XSI_TYPE_EXISTS                  = "SELECT EXISTS(" + QUERY_EXPERIMENT_BY_ID_AND_XSI_TYPE + ")";
    private static final String QUERY_EXPERIMENT_BY_PROJECT_ID_OR_LABEL_AND_XSI_TYPE        = "SELECT " +
                                                                                              "    x.id " +
                                                                                              "FROM " +
                                                                                              "    xnat_experimentdata x " +
                                                                                              "        LEFT JOIN xdat_meta_element m ON x.extension = m.xdat_meta_element_id " +
                                                                                              "        LEFT JOIN xnat_experimentdata_share s ON x.id = s.sharing_share_xnat_experimentda_id " +
                                                                                              "WHERE " +
                                                                                              "    (:idOrLabel IN (x.id, x.label) AND x.project = :projectId OR :idOrLabel IN (s.sharing_share_xnat_experimentda_id, s.label) AND s.project = :projectId) AND " +
                                                                                              "    m.element_name = :xsiType";
    private static final String QUERY_EXPERIMENT_BY_PROJECT_ID_OR_LABEL_AND_XSI_TYPE_EXISTS = "SELECT EXISTS(" + QUERY_EXPERIMENT_BY_PROJECT_ID_OR_LABEL_AND_XSI_TYPE + ")";

    private final NamedParameterJdbcTemplate _template;
}
