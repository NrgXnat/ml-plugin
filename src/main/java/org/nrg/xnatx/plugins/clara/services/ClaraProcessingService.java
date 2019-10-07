package org.nrg.xnatx.plugins.clara.services;

import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.security.UserI;

public interface ClaraProcessingService {
    /**
     * Launches a run of the specified {@link ClaraTrainconfig training configuration}.
     *
     * @param user          The user requesting the training run launch.
     * @param configuration The configuration to use with the launch.
     *
     * @return A token that can be used to check the status of the training run.
     */
    String launch(final UserI user, final ClaraTrainconfig configuration);

    /**
     * Gets the status of the training run indicated by the ID.
     *
     * @param user  The user requesting the training run status.
     * @param runId The ID of the training run.
     *
     * @return The status of the specified training run.
     */
    String getRunStatus(final UserI user, final String runId);
}
