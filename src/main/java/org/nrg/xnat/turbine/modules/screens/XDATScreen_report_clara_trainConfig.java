/*
 * Machine Learning Plugin: org.nrg.xnat.turbine.modules.screens.XDATScreen_report_clara_trainConfig
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.turbine.modules.screens;

import lombok.extern.slf4j.Slf4j;
import org.apache.turbine.util.RunData;
import org.apache.velocity.context.Context;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.turbine.modules.screens.SecureReport;

import java.io.FileNotFoundException;

@SuppressWarnings("unused")
@Slf4j
public class XDATScreen_report_clara_trainConfig extends SecureReport {
    @Override
    public void finalProcessing(final RunData data, final Context context) {
        final ClaraTrainconfig om = new ClaraTrainconfig(item);
        context.put("om", om);
        log.debug("Loaded ClaraTrainconfig with ID {} as context parameter 'om'.", om.getId());
        setDefaultTabs(DEFAULT_TABS);
        try {
            cacheTabs(context, CLARA_TRAINCONFIG_TABS);
        } catch (FileNotFoundException e) {
            log.warn("An error occurred trying to cache tabs from the folder {}", CLARA_TRAINCONFIG_TABS);
        }
    }

    private static final String CLARA_TRAINCONFIG_TABS = "clara_trainConfig/tabs";
    private static final String DEFAULT_TABS            = "clara_trainConfig_summary_details";
}
