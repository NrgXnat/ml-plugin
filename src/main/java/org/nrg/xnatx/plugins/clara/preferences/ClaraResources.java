/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.preferences.Messages
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.preferences;

import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import org.springframework.stereotype.Service;

@Service
public class ClaraResources {
    public ClaraResources() {
        _resources = ResourceBundle.getBundle(BUNDLE_NAME);
    }

    public String getMessage(final String key, final Object... params) {
        try {
            return params.length == 0 ? _resources.getString(key) : MessageFormat.format(_resources.getString(key), params);
        } catch (MissingResourceException e) {
            return '!' + key + '!';
        }
    }

    private static final String BUNDLE_NAME = "org.nrg.xnatx.plugins.clara.preferences.clara-plugin-messages.properties";

    private final ResourceBundle _resources;
}
