package org.nrg.xnatx.plugins.clara.converters;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.nrg.xdat.model.ClaraParameterizedconfigI;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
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
        writeNonBlankField(generator, "collectionId", trainConfig.getCollectionId());
        writeNonBlankField(generator, "type", trainConfig.getType());
        writeNonNullNumber(generator, "epochs", trainConfig.getEpochs());
        writeNonNullNumber(generator, "num_training_epoch_per_valid", trainConfig.getNumTrainingEpochPerValid());
        writeNonNullNumber(generator, "learning_rate", trainConfig.getLearningRate());
        writeNonNullBoolean(generator, "multi_gpu", trainConfig.getMultiGpu());
        writeNonNullBoolean(generator, "use_scanning_window", trainConfig.getMultiGpu());
        generator.writeObjectField("configuration", trainConfig.getConfiguration());
        generator.writeObjectField("dataset", trainConfig.getDataset());
        generator.writeEndObject();
    }
}
