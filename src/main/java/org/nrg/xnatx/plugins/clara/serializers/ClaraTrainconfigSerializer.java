/*
 * xnatx-clara: org.nrg.xft.serializers.ItemISerializer
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara.serializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.services.SerializerService;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xft.serializers.AbstractXftSerializer;
import org.nrg.xft.serializers.Serializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Serializer(appliesTo = ClaraTrainconfig.class)
@Slf4j
public class ClaraTrainconfigSerializer extends AbstractXftSerializer<ClaraTrainconfig> {
    @Autowired
    public ClaraTrainconfigSerializer(final SerializerService serializer) {
        super(serializer.getObjectMapper());
    }

    @Override
    protected void serializeImpl(final ClaraTrainconfig config, final JsonGenerator generator, final SerializerProvider provider) throws IOException {
        writeField(generator, "epochs", config.getEpochs());
        writeField(generator, "multi_gpu", config.getMultiGpu());
        writeField(generator, "num_training_epoch_per_valid", config.getNumTrainingEpochPerValid());
        writeField(generator, "learning_rate", config.getLearningRate());
        writeNonNullField(generator, "use_scanning_window", config.getUseScanningWindow());

        startObject(generator, "train");

        writeArgsSection(generator, "model", config.getTrain_model());
        writeArgsSection(generator, "loss", config.getTrain_loss());
        writeArgsSection(generator, "optimizer", config.getTrain_optimizer());
        writeArgsSection(generator, "lr_policy", config.getTrain_lrPolicy());
        writeArgsSection(generator, "image_pipeline", config.getTrain_imagePipeline());
        writeArgsSection(generator, "pre_transforms", config.getTrain_preTransforms_preTransform());

        endObject(generator);

        startObject(generator, "validate");

        writeArgsSection(generator, "metric", config.getValidate_metrics());
        writeArgsSection(generator, "inferer", config.getValidate_inferer());
        writeArgsSection(generator, "image_pipeline", config.getValidate_imagePipeline());
        writeArgsSection(generator, "pre_transforms", config.getValidate_preTransforms_preTransform());

        endObject(generator);
    }
}
