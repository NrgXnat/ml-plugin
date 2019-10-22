/*
 * GENERATED FILE
 * Created on Mon Oct 21 21:40:20 CDT 2019
 *
 */

package org.nrg.xdat.om.base;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Hashtable;
import org.nrg.xdat.om.base.auto.AutoClaraModel;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;

/**
 * Override of generated implementation of this class to provide JSON conversion methods.
 **/
@SuppressWarnings("unused")
public abstract class BaseClaraModel extends AutoClaraModel {
    public BaseClaraModel(final ItemI item) {
        super(item);
    }

    public BaseClaraModel(final UserI user) {
        super(user);
    }

    /**
     * @deprecated Use {@link #BaseClaraModel(UserI user)).
     */
    @SuppressWarnings("DeprecatedIsStillUsed")
    @Deprecated
    public BaseClaraModel() {
    }

    public BaseClaraModel(final Hashtable properties, final UserI user) {
        super(properties, user);
    }

    public OutputStream getModelData() {
        // TODO: Rig up to return model resource data.
        return null;
    }

    public void setModelData(final InputStream incoming) {
        // TODO: Rig up to store model resource data.
    }
}
