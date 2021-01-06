/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.exceptions.ClaraException
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.exceptions;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.nrg.xft.security.UserI;

@SuppressWarnings("unused")
@Getter
@Accessors(prefix = "_")
public class ClaraException extends RuntimeException {
    public ClaraException() {
        this(null, null, null);
    }

    public ClaraException(final String message) {
        this(null, null, message);
    }

    public ClaraException(final Throwable cause) {
        this(null, cause, null);
    }

    public ClaraException(final Throwable cause, final String message) {
        this(null, cause, message);
    }

    public ClaraException(final UserI user) {
        this(user, null, null);
    }

    public ClaraException(final UserI user, final String message) {
        this(user, null, message);
    }

    public ClaraException(final UserI user, final Throwable cause) {
        this(user, cause, null);
    }

    public ClaraException(final UserI user, final Throwable cause, final String message) {
        super(message, cause);
        _user = null;
    }

    public Object getParameter(final String name) {
        return _parameters.get(name);
    }

    public void setParameter(final String name, final Object value) {
        _parameters.put(name, value);
    }

    private final Map<String, Object> _parameters = new HashMap<>();

    private final UserI _user;
}
