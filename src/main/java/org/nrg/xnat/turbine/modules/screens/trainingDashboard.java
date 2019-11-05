/*
 * web: org.nrg.xnat.turbine.modules.screens.trainingDashboard
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2017, Washington University School of Medicine and Howard Hughes Medical Institute
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.turbine.modules.screens;

import org.apache.turbine.util.RunData;
import org.apache.velocity.context.Context;
import org.nrg.xdat.turbine.modules.screens.SecureReport;

public class trainingDashboard extends SecureReport {

    @Override
    public void finalProcessing(RunData data, Context context) {
        try{
            String projectId = (String)om.getProperty("id");
            context.put("project",om);
        }
        catch(Exception e){

        }
    }
}
