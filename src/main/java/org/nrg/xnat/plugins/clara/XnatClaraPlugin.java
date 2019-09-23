/*
 * xnat-template: org.nrg.xnat.plugins.template.plugin.XnatTemplatePlugin
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.plugins.clara;

import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.annotations.XnatDataModel;
import org.nrg.framework.annotations.XnatPlugin;
import org.nrg.xdat.bean.ClaraTrainconfigBean;
import org.springframework.context.annotation.ComponentScan;

@XnatPlugin(value = "claraPlugin", name = "XNAT Clara Development Plugin",
            dataModels = @XnatDataModel(value = ClaraTrainconfigBean.SCHEMA_ELEMENT_NAME,
                                        singular = "Training Configuration",
                                        plural = "Training Configurations",
                                        code = "CTC"),
            logConfigurationFile = "clara-plugin-logback.xml")
@ComponentScan({"org.nrg.xnat.plugins.clara.preferences",
                "org.nrg.xnat.plugins.clara.rest",
                "org.nrg.xnat.plugins.clara.services.impl"})
@Slf4j
public class XnatClaraPlugin {
    public XnatClaraPlugin() {
        log.info("Creating the XnatClaraPlugin configuration class");
    }
}
