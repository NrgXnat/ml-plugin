/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.converters.ParameterizedConfigSerializer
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
import org.apache.commons.lang3.StringUtils;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xnatx.plugins.collection.converters.DatasetSerializer;

@Slf4j
public class ParameterizedConfigSerializer extends DatasetSerializer<ClaraParameterizedconfig> {
    public ParameterizedConfigSerializer() {
        super(ClaraParameterizedconfig.class);
    }

    @Override
    public void serialize(final ClaraParameterizedconfig configuration, final JsonGenerator generator, final SerializerProvider serializer) throws IOException {
        generator.writeStartObject();

        writeNonBlankJson(generator, "template", configuration.getTemplate());

        final String parameterizable = configuration.getParameterizable();
        if (StringUtils.startsWithAny(parameterizable, "[", "{")) {
            log.info("Writing parameterizable as raw JSON object");
            writeNonBlankJson(generator, "parameterizable", parameterizable);
        } else {
            log.info("Writing parameterizable as string field");
            writeNonBlankField(generator, "parameterizable", parameterizable);
        }

        generator.writeEndObject();
    }
}
