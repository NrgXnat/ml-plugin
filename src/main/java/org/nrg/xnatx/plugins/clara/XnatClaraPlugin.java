/*
 * Clara Plugin: org.nrg.xnatx.plugins.clara.XnatClaraPlugin
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;
import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.annotations.XnatDataModel;
import org.nrg.framework.annotations.XnatPlugin;
import org.nrg.xdat.om.ClaraModel;
import org.nrg.xdat.om.ClaraParameterizedconfig;
import org.nrg.xdat.om.ClaraTrainconfig;
import org.nrg.xdat.om.ClaraTrainsession;
import org.nrg.xnatx.plugins.clara.converters.ParameterizedConfigDeserializer;
import org.nrg.xnatx.plugins.clara.converters.ParameterizedConfigSerializer;
import org.nrg.xnatx.plugins.clara.converters.TrainconfigDeserializer;
import org.nrg.xnatx.plugins.clara.converters.TrainconfigSerializer;
import org.nrg.xnatx.plugins.clara.converters.TrainsessionDeserializer;
import org.nrg.xnatx.plugins.clara.converters.TrainsessionSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@XnatPlugin(value = "claraPlugin", name = "XNAT Clara Development Plugin",
            dataModels = {@XnatDataModel(value = ClaraTrainconfig.SCHEMA_ELEMENT_NAME,
                                         singular = "Training Configuration",
                                         plural = "Training Configurations",
                                         code = "CTC"),
                          @XnatDataModel(value = ClaraTrainsession.SCHEMA_ELEMENT_NAME,
                                         singular = "Clara Training Run",
                                         plural = "Clara Training Runs",
                                         code = "CTR"),
                          @XnatDataModel(value = ClaraModel.SCHEMA_ELEMENT_NAME,
                                         singular = "Clara Model",
                                         plural = "Clara Models",
                                         code = "CM")},
            logConfigurationFile = "clara-plugin-logback.xml")
@ComponentScan({"org.nrg.xft.serializers",
                "org.nrg.xnatx.plugins.clara.preferences",
                "org.nrg.xnatx.plugins.clara.rest",
                "org.nrg.xnatx.plugins.clara.services.impl"})
@Slf4j
public class XnatClaraPlugin {
    @Bean
    public Module claraModule() {
        final SimpleModule module = new SimpleModule();
        module.addDeserializer(ClaraParameterizedconfig.class, new ParameterizedConfigDeserializer());
        module.addDeserializer(ClaraTrainconfig.class, new TrainconfigDeserializer());
        module.addDeserializer(ClaraTrainsession.class, new TrainsessionDeserializer());
        module.addSerializer(ClaraParameterizedconfig.class, new ParameterizedConfigSerializer());
        module.addSerializer(ClaraTrainconfig.class, new TrainconfigSerializer());
        module.addSerializer(ClaraTrainsession.class, new TrainsessionSerializer());
        return module;
    }
}
