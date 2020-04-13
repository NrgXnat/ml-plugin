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
                case "project":
                    configuration.setProject(parser.getText());
                    break;
                case "label":
                    configuration.setLabel(parser.getText());
                    break;
                case "type":
                    configuration.setType(parser.getText());
                    break;
                case "collectionId":
                    configuration.setCollectionId(parser.getText());
                    break;
                case "epochs":
                    configuration.setEpochs(parser.getIntValue());
                    break;
                case "num_training_epoch_per_valid":
                    configuration.setNumTrainingEpochPerValid(parser.getIntValue());
                    break;
                case "learning_rate":
                    configuration.setLearningRate(parser.getDoubleValue());
                    break;
                case "multi_gpu":
                    configuration.setMultiGpu(parser.getBooleanValue());
                    break;
                case "use_scanning_window":
                    configuration.setUseScanningWindow(parser.getBooleanValue());
                    break;
                case "configuration":
                    log.info("Trying to do the configuration now");
                    try {
                        configuration.setConfiguration((ClaraParameterizedconfigI) context.readValue(parser, ClaraParameterizedconfig.class));
                    } catch (Exception e) {
                        log.error("An error occurred trying to set the configuration", e);
                    }
//                    if (parser.getCurrentToken() == JsonToken.START_OBJECT) {
//                        // context.readTree(parser)
//                        configuration.setConfiguration("");
//                    } else {
//                        configuration.setConfiguration(parser.getText());
//                    }
//                    final ClaraParameterizedconfig config = new ClaraParameterizedconfig();
//                    config.setFromJson(node.get("configuration"));
//                    try {
//                        configuration.setConfiguration((ClaraParameterizedconfigI) config);
//                    } catch (Exception e) {
//                        log.error("An error occurred trying to set the configuration for the training config: {}", node.get("configuration"), e);
//                        throw new ClaraException(e);
//                    }
                    break;
                case "dataset":
                    log.info("Trying to do the dataset now");
                    try {
                        configuration.setDataset((ClaraParameterizedconfigI) context.readValue(parser, ClaraParameterizedconfig.class));
                    } catch (Exception e) {
                        log.error("An error occurred trying to set the dataset", e);
                    }
//                    if (parser.getCurrentToken() == JsonToken.START_OBJECT) {
//                        // context.readTree(parser)
//                        configuration.setDataset("");
//                    } else {
//                        configuration.setDataset(parser.getText());
//                    }
//                    final ClaraParameterizedconfig dataset = new ClaraParameterizedconfig();
//                    dataset.setFromJson(node.get("dataset"));
//                    try {
//                        configuration.setDataset((ClaraParameterizedconfigI) dataset);
//                    } catch (Exception e) {
//                        log.error("An error occurred trying to set the dataset for the training config: {}", node.get("dataset"), e);
//                        throw new ClaraException(e);
//                    }
            }
        }
        return configuration;
    }
}
