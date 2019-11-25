package org.nrg.xnat.turbine.modules.screens;
import org.apache.turbine.util.RunData;
import org.apache.velocity.context.Context;
import org.nrg.xdat.turbine.modules.screens.SecureReport;

public class XDATScreen_report_clara_model extends SecureReport {
    public static org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(XDATScreen_report_clara_model.class);
    /* (non-Javadoc)
     * @see org.nrg.xdat.turbine.modules.screens.SecureReport#finalProcessing(org.apache.turbine.util.RunData, org.apache.velocity.context.Context)
     */
    public void finalProcessing(RunData data, Context context) {
        try{
            org.nrg.xdat.om.ClaraModel om = new org.nrg.xdat.om.ClaraModel(item);
            context.put("om",om);
            System.out.println("Loaded om object (org.nrg.xdat.om.ClaraModel) as context parameter 'om'.");

            setDefaultTabs("clara_model_summary_details");
            cacheTabs(context, "clara_model/tabs");
        }
        catch(Exception e){}
    }
}
