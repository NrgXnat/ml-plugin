/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.converters.TrainsessionSerializer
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
import org.nrg.xdat.om.ClaraTrainsession;
import org.nrg.xnatx.plugins.collection.converters.DatasetSerializer;

@Slf4j
public class TrainsessionSerializer extends DatasetSerializer<ClaraTrainsession> {
    public TrainsessionSerializer() {
        super(ClaraTrainsession.class);
    }

    @Override
    public void serialize(final ClaraTrainsession trainSession, final JsonGenerator generator, final SerializerProvider serializer) throws IOException {
        generator.writeStartObject();
        writeNonBlankField(generator, "id", trainSession.getId());
        writeNonBlankField(generator, "label", trainSession.getLabel());
        writeNonBlankField(generator, "description", trainSession.getDescription());
        writeNonBlankField(generator, "project", trainSession.getProject());
        writeNonBlankField(generator, "trainConfigId", trainSession.getTrainconfigId());
        writeNonBlankField(generator, "modelId", trainSession.getModelId());
        writeNonBlankField(generator, "collectionId", trainSession.getCollectionId());
        writeNonBlankField(generator, "parameters", trainSession.getParameters());
        writeNonNullField(generator, "launchTime", trainSession.getLaunchtime());
        writeNonNullField(generator, "completionTime", trainSession.getCompletiontime());
        writeNonBlankField(generator, "notes", trainSession.getNotes());
        writeNonBlankField(generator, "processingId", trainSession.getProcessingId());
        writeNonBlankField(generator, "status", trainSession.getStatus());
        writeMetadata(generator, trainSession);
        generator.writeEndObject();
    }
}
