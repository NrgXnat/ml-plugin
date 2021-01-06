/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.preferences.ClaraResources
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.preferences;

import java.util.Locale;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Service;

@Service
public class ClaraResources {
    public ClaraResources() {
        _resources = new ResourceBundleMessageSource();
        _resources.setBasename(BUNDLE_NAME);
    }

    public String getMessage(final String key, final Object... params) {
        try {
            return _resources.getMessage(key, params, Locale.getDefault());
        } catch (NoSuchMessageException e) {
            return '!' + key + '!';
        }
    }

    private static final String BUNDLE_NAME = "org.nrg.xnatx.plugins.clara.preferences.clara-messages";

    private final ResourceBundleMessageSource _resources;
}
