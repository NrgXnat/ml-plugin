/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.serializers.ClaraTrainconfigMixin
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.serializers;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrg.xdat.model.XnatProjectdataI;
import org.nrg.xdat.om.*;
import org.nrg.xdat.schema.SchemaElement;
import org.nrg.xdat.security.SecurityValues;

public abstract class ClaraTrainconfigMixin {
    public abstract ClaraAbstractprojectasset getClaraAbstractProjectAsset();
    public abstract XnatGenericdata getGenericdata();
    public abstract XnatExperimentdata getExperimentdata();
    public abstract XnatProjectdataI getFirstProject();
    public abstract XnatExperimentdata getLightCopy();
    public abstract XnatProjectdata getProjectData();

    @JsonIgnore
    public abstract SecurityValues getSecurityTags();

    @JsonIgnore
    public abstract XnatValidationdata getValidation();

    public abstract XnatInvestigatordata getInvestigator();
    public abstract SchemaElement getSchemaElement();

}
