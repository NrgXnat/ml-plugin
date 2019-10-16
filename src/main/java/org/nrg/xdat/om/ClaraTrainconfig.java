/*
 * GENERATED FILE
 * Created on Tue Oct 15 13:44:20 CDT 2019
 *
 */

package org.nrg.xdat.om;

import java.util.Hashtable;
import org.nrg.xdat.om.base.BaseClaraTrainconfig;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;
import org.nrg.xft.serializers.SerializeWith;
import org.nrg.xnatx.plugins.clara.serializers.ClaraTrainconfigSerializer;

@SerializeWith(ClaraTrainconfigSerializer.class)
@SuppressWarnings("unused")
public class ClaraTrainconfig extends BaseClaraTrainconfig {
    public ClaraTrainconfig(final ItemI item) {
        super(item);
    }

    public ClaraTrainconfig(final UserI user) {
        super(user);
    }

    /**
     * @deprecated Use {@link #ClaraTrainconfig(UserI user)}.
     */
    public ClaraTrainconfig() {}

    public ClaraTrainconfig(final Hashtable properties, final UserI user) {
        super(properties, user);
    }
}
