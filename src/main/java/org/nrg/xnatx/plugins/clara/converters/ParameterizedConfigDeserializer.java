package org.nrg.xnatx.plugins.clara.converters;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xnatx.plugins.collection.converters.DatasetDeserializer;

public class ParameterizedConfigDeserializer extends DatasetDeserializer<ClaraParameterizedconfig> {
    public ParameterizedConfigDeserializer() {
        super(ClaraParameterizedconfig.class);
    }

    @Override
    public ClaraParameterizedconfig deserialize(final JsonParser parser, final DeserializationContext context) throws IOException {
        final JsonNode                 node   = parser.getCodec().readTree(parser);
        final ClaraParameterizedconfig config = getInstance();
        config.setFromJson(node);
        return config;
    }
}
