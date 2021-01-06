/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.converters.ParameterizedConfigDeserializer
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.converters;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import java.io.IOException;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xnatx.plugins.collection.converters.DatasetDeserializer;

public class ParameterizedConfigDeserializer extends DatasetDeserializer<ClaraParameterizedconfig> {
    public ParameterizedConfigDeserializer() {
        super(ClaraParameterizedconfig.class);
    }

    @Override
    public ClaraParameterizedconfig deserialize(final JsonParser parser, final DeserializationContext context) throws IOException {
        if (parser.getCurrentToken() != JsonToken.START_OBJECT) {
            throw new IOException("invalid start marker");
        }

        final ClaraParameterizedconfig config = new ClaraParameterizedconfig();
        while (parser.nextToken() != JsonToken.END_OBJECT) {
            final String field = parser.getCurrentName();
            parser.nextToken();  //move to next token in string
            switch (field) {
                case "template":
                    config.setTemplate(stringify(parser, context));
                    break;
                case "parameterizable":
                    config.setParameterizable(stringify(parser, context));
                    break;
            }
        }
        return config;
    }
}
