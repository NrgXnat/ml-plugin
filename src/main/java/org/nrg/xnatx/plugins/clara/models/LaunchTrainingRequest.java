/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.models.TrainingSessionLaunchModel
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.models;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@ApiModel(description = "Provides a container for the properties required to launch a Clara training session.")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(prefix = "_")
public class LaunchTrainingRequest implements Serializable {
    @ApiModelProperty("Indicates the ID for the training session instance. This can be left blank when creating a new training session instance, and can provide the ID value when queuing a training session for launch.")
    private String _sessionId;

    @ApiModelProperty("Indicates the username of the user launching the training session instance.")
    private String _username;

    @ApiModelProperty("Provides a label for the training session instance. If no value is provided, a label is generated automatically.")
    private String _label;

    @ApiModelProperty(value = "Indicates the model to use for the training session.", required = true)
    private String _modelId;

    @ApiModelProperty(value = "Indicates the training configuration to use for the training session.", required = true)
    private String _configurationId;

    @ApiModelProperty(value = "Indicates the data collection to use for the training session.", required = true)
    private long _collectionId;

    @ApiModelProperty("Provides the parameters for the training session. The keys in the map are JSON paths indicating particular items in the training configuration template, while the values in the map indicate the value to be set for the corresponding item.")
    private Map<String, String> _parameters;
}
