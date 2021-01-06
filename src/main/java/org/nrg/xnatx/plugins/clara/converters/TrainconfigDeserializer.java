/*
 * Machine Learning Plugin: org.nrg.xnatx.plugins.clara.converters.TrainconfigDeserializer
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
import lombok.extern.slf4j.Slf4j;
import org.nrg.xdat.model.ClaraParameterizedconfigI;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xnatx.plugins.collection.converters.DatasetDeserializer;

@Slf4j
public class TrainconfigDeserializer extends DatasetDeserializer<ClaraTrainconfig> {
    public TrainconfigDeserializer() {
        super(ClaraTrainconfig.class);
    }

    @Override
    public ClaraTrainconfig deserialize(final JsonParser parser, final DeserializationContext context) throws IOException {
        if (parser.getCurrentToken() != JsonToken.START_OBJECT) {
            throw new IOException("invalid start marker");
        }

        final ClaraTrainconfig configuration = new ClaraTrainconfig();
        while (parser.nextToken() != JsonToken.END_OBJECT) {
            final String field = parser.getCurrentName();
            parser.nextToken();  //move to next token in string
            switch (field) {
                case "id":
                    configuration.setId(parser.getText());
                    break;
                case "project":
                    configuration.setProject(parser.getText());
                    break;
                case "label":
                    configuration.setLabel(parser.getText());
                    break;
                case "type":
                    configuration.setType(parser.getText());
                    break;
                case "configuration":
                    log.info("Trying to do the configuration now");
                    try {
                        configuration.setConfiguration((ClaraParameterizedconfigI) context.readValue(parser, ClaraParameterizedconfig.class));
                    } catch (Exception e) {
                        log.error("An error occurred trying to set the configuration", e);
                    }
                    break;
                case "dataset":
                    log.info("Trying to do the dataset now");
                    try {
                        configuration.setDataset((ClaraParameterizedconfigI) context.readValue(parser, ClaraParameterizedconfig.class));
                    } catch (Exception e) {
                        log.error("An error occurred trying to set the dataset", e);
                    }
                case "acquisitionSite":
                    configuration.setAcquisitionSite(parser.getText());
                    break;
                case "note":
                    configuration.setNote(parser.getText());
                    break;
            }
        }
        return configuration;
    }
}
