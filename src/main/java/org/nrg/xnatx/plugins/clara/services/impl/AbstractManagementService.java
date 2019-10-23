/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.services.impl.AbstractManagementService
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.services.impl;

import static lombok.AccessLevel.PROTECTED;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.nrg.xapi.exceptions.NotFoundException;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@Getter(PROTECTED)
@Accessors(prefix = "_")
public abstract class AbstractManagementService {
    protected AbstractManagementService(final NamedParameterJdbcTemplate template, final ClaraResources resources, final String dataType) {
        _template = template;
        _resources = resources;
        _dataType = dataType;

        final ImmutableMap<String, String> parameter = ImmutableMap.of(DATA_TYPE_PARAMETER, dataType);
        _queryObjectsOfTypeInProject = StringSubstitutor.replace(QUERY_OBJECTS_OF_TYPE_IN_PROJECT, parameter);
        _queryObjectById = StringSubstitutor.replace(QUERY_OBJECT_BY_ID, parameter);
        _queryObjectInProjectByIdOrLabel = StringSubstitutor.replace(QUERY_OBJECT_IN_PROJECT_BY_ID_OR_LABEL, parameter);
    }

    protected String getNewExperimentId() {
        try {
            return ClaraTrainconfig.CreateNewID();
        } catch (Exception e) {
            throw new ClaraException(e, "An error occurred trying to create a new experiment ID");
        }
    }

    protected Map<String, String> getObjectsInProject(final String project) {
        return _template.queryForList(_queryObjectsOfTypeInProject, new MapSqlParameterSource("project", project)).stream().collect(Collectors.toMap(config -> (String) config.get("id"), config -> (String) config.get("label")));
    }

    protected String resolveIdOrLabelInProject(final String project, final String idOrLabel) throws NotFoundException {
        final boolean hasProject = StringUtils.isNotBlank(project);
        final String  resolvedId = hasProject ? _template.queryForObject(_queryObjectInProjectByIdOrLabel, new MapSqlParameterSource("project", project).addValue("idOrLabel", idOrLabel), String.class) : idOrLabel;
        if (StringUtils.isBlank(resolvedId)) {
            throw hasProject ? new NotFoundException(getNotFoundMessage(idOrLabel)) : new NotFoundException(getNotFoundMessage(project, idOrLabel));
        }
        return resolvedId;
    }

    protected String getNotFoundMessage(final String project, final String idOrLabel) {
        return getMessage("object.not.found.by.projectandlabel", getDataType(), project, idOrLabel);
    }

    protected String getNotFoundMessage(final String objectId) {
        return getMessage("object.not.found.by.objectid", getDataType(), objectId);
    }

    protected String getMessage(final String key, final Object... parameters) {
        return getResources().getMessage(key, parameters);
    }

    private static final String DATA_TYPE_PARAMETER                    = "dataType";
    private static final String QUERY_OBJECTS_OF_TYPE_IN_PROJECT       = "SELECT "
                                                                         + "    id, "
                                                                         + "    coalesce(s.label, e.label) AS label "
                                                                         + "FROM "
                                                                         + "    xnat_experimentdata e "
                                                                         + "    LEFT JOIN xnat_experimentdata_share s ON e.id = s.sharing_share_xnat_experimentda_id AND s.project = :project "
                                                                         + "    LEFT JOIN xdat_meta_element m ON e.extension = m.xdat_meta_element_id "
                                                                         + "WHERE "
                                                                         + "    m.element_name = '${dataType}' AND "
                                                                         + "    (e.project = :project OR s.project = :project)";
    private static final String QUERY_OBJECT_BY_ID                     = "SELECT "
                                                                         + "    e.id "
                                                                         + "FROM "
                                                                         + "    xnat_experimentdata e "
                                                                         + "    LEFT JOIN xdat_meta_element m ON e.extension = m.xdat_meta_element_id "
                                                                         + "WHERE "
                                                                         + "    m.element_name = '${dataType}' AND "
                                                                         + "    e.id = :id";
    private static final String QUERY_OBJECT_IN_PROJECT_BY_ID_OR_LABEL = "SELECT "
                                                                         + "    e.id AS id "
                                                                         + "FROM "
                                                                         + "    xnat_experimentdata e "
                                                                         + "    LEFT JOIN xnat_experimentdata_share s ON e.id = s.sharing_share_xnat_experimentda_id AND s.project = :project "
                                                                         + "    LEFT JOIN xdat_meta_element m ON e.extension = m.xdat_meta_element_id "
                                                                         + "WHERE "
                                                                         + "    m.element_name = '${dataType}' AND "
                                                                         + "    (((e.id = :idOrLabel OR e.label = :idOrLabel) AND e.project = :project) OR "
                                                                         + "     ((s.sharing_share_xnat_experimentda_id = :idOrLabel OR s.label = :idOrLabel) AND s.project = :project))";

    private final NamedParameterJdbcTemplate _template;
    private final ClaraResources             _resources;
    private final String                     _dataType;
    private final String                     _queryObjectsOfTypeInProject;
    private final String                     _queryObjectById;
    private final String                     _queryObjectInProjectByIdOrLabel;
}
