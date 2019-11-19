/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.models.DataSetModelTestsConfig
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.models;

import org.nrg.framework.configuration.SerializerConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SerializerConfig.class)
public class DataSetModelTestsConfig {
}
