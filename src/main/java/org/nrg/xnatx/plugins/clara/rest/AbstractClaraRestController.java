/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.rest.AbstractClaraRestController
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.rest;

import org.apache.commons.lang3.StringUtils;
import org.nrg.xapi.exceptions.DataFormatException;
import org.nrg.xapi.rest.AbstractXapiRestController;
import org.nrg.xdat.om.XnatExperimentdata;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;

public class AbstractClaraRestController extends AbstractXapiRestController {
    protected AbstractClaraRestController(final UserManagementServiceI userManagementService, final RoleHolder roleHolder) {
        super(userManagementService, roleHolder);
    }

    protected void validateExperimentId(final String experimentId, final XnatExperimentdata experiment) throws DataFormatException {
        if (!StringUtils.equals(experimentId, experiment.getId())) {
            throw new DataFormatException("The experiment you're trying to change is " + experimentId + " but that doesn't match the submitted object.");
        }
    }

    protected void validateExperimentIdOrLabel(final String projectId, final String idOrLabel, final XnatExperimentdata experiment) throws DataFormatException {
        if (StringUtils.equalsAny(idOrLabel, experiment.getId(), experiment.getLabel()) && StringUtils.equals(projectId, experiment.getProject())) {
            return;
        }
        if (experiment.getSharing_share().stream().noneMatch(share -> StringUtils.equals(projectId, share.getProject()) && StringUtils.equals(idOrLabel, share.getLabel()))) {
            throw new DataFormatException("The configuration you're trying to change is " + idOrLabel + " in the project " + projectId + " but that doesn't match the submitted configuration.");
        }
    }
}
