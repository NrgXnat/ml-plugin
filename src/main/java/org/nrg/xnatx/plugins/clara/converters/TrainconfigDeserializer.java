package org.nrg.xnatx.plugins.clara.converters;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.nrg.xdat.model.ClaraParameterizedconfigI;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.collection.converters.DatasetDeserializer;

@Slf4j
public class TrainconfigDeserializer extends DatasetDeserializer<ClaraTrainconfig> {
    public TrainconfigDeserializer() {
        super(ClaraTrainconfig.class);
    }

    @Override
    public ClaraTrainconfig deserialize(final JsonParser parser, final DeserializationContext context) throws IOException {
        final JsonNode node = parser.getCodec().readTree(parser);

        final ClaraTrainconfig configuration = getInstance(node);
        if (node.has("project")) {
            configuration.setProject(node.get("project").textValue());
        }
        if (node.has("label")) {
            configuration.setLabel(node.get("label").textValue());
        }
        if (node.has("type")) {
            configuration.setType(node.get("type").textValue());
        }
        if (node.has("collectionId")) {
            configuration.setCollectionId(node.get("collectionId").textValue());
        }
        if (node.has("epochs")) {
            configuration.setEpochs(node.get("epochs").intValue());
        }
        if (node.has("num_training_epoch_per_valid")) {
            configuration.setNumTrainingEpochPerValid(node.get("num_training_epoch_per_valid").intValue());
        }
        if (node.has("learning_rate")) {
            configuration.setLearningRate(node.get("learning_rate").doubleValue());
        }
        if (node.has("multi_gpu")) {
            configuration.setMultiGpu(node.get("multi_gpu").booleanValue());
        }
        if (node.has("use_scanning_window")) {
            configuration.setUseScanningWindow(node.get("use_scanning_window").booleanValue());
        }
        if (node.has("configuration")) {
            final ClaraParameterizedconfig config = new ClaraParameterizedconfig();
            config.setFromJson(node.get("configuration"));
            try {
                configuration.setConfiguration((ClaraParameterizedconfigI) config);
            } catch (Exception e) {
                log.error("An error occurred trying to set the configuration for the training config: {}", node.get("configuration"), e);
                throw new ClaraException(e);
            }
        }
        if (node.has("dataset")) {
            final ClaraParameterizedconfig dataset = new ClaraParameterizedconfig();
            dataset.setFromJson(node.get("dataset"));
            try {
                configuration.setDataset((ClaraParameterizedconfigI) dataset);
            } catch (Exception e) {
                log.error("An error occurred trying to set the dataset for the training config: {}", node.get("dataset"), e);
                throw new ClaraException(e);
            }
        }
        return configuration;
    }
}
