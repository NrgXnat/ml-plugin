/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.converters.TrainconfigSerializer
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.converters;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xnatx.plugins.collection.converters.DatasetSerializer;

@Slf4j
public class TrainconfigSerializer extends DatasetSerializer<ClaraTrainconfig> {
    public TrainconfigSerializer() {
        super(ClaraTrainconfig.class);
    }

    @Override
    public void serialize(final ClaraTrainconfig trainConfig, final JsonGenerator generator, final SerializerProvider serializer) throws IOException {
        generator.writeStartObject();
        writeNonBlankField(generator, "id", trainConfig.getId());
        writeNonBlankField(generator, "label", trainConfig.getLabel());
        writeNonBlankField(generator, "description", trainConfig.getDescription());
        writeNonBlankField(generator, "project", trainConfig.getProject());
        writeNonBlankField(generator, "type", trainConfig.getType());
        generator.writeObjectField("configuration", trainConfig.getConfiguration());
        generator.writeObjectField("dataset", trainConfig.getDataset());
        writeMetadata(generator, trainConfig);
        generator.writeEndObject();
    }
}
