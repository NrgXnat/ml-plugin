/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.models.DataSetExperiment
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.models;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.experimental.Accessors;

@ApiModel(description = "Provides a container for Clara data experiment resources.")
@Data
@Accessors(prefix = "_")
public class DataSetExperiment {
    private final String _image;
    private final String _label;
}
