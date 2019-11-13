/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.XnatClaraPlugin
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara;

import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.annotations.XnatDataModel;
import org.nrg.framework.annotations.XnatPlugin;
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.om.ClaraTrainsession;
import org.springframework.context.annotation.ComponentScan;

@XnatPlugin(value = "claraPlugin", name = "XNAT Clara Development Plugin",
            dataModels = {@XnatDataModel(value = ClaraTrainconfig.SCHEMA_ELEMENT_NAME,
                                         singular = "Training Configuration",
                                         plural = "Training Configurations",
                                         code = "CTC"),
                          @XnatDataModel(value = ClaraTrainsession.SCHEMA_ELEMENT_NAME,
                                         singular = "Clara Training Run",
                                         plural = "Clara Training Runs",
                                         code = "CTR"),
                          @XnatDataModel(value = ClaraModel.SCHEMA_ELEMENT_NAME,
                                         singular = "Clara Model",
                                         plural = "Clara Models",
                                         code = "CM")},
            logConfigurationFile = "clara-plugin-logback.xml")
@ComponentScan({"org.nrg.xft.serializers",
                "org.nrg.xnatx.plugins.clara.preferences",
                "org.nrg.xnatx.plugins.clara.rest",
                "org.nrg.xnatx.plugins.clara.services.impl"})
@Slf4j
public class XnatClaraPlugin {
}
