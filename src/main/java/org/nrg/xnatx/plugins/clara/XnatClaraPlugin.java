/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.XnatClaraPlugin
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.annotations.XnatDataModel;
import org.nrg.framework.annotations.XnatPlugin;
import org.nrg.framework.utilities.Reflection;
import org.nrg.xdat.base.BaseElement;
import org.nrg.xdat.bean.ClaraTrainconfigBean;
import org.nrg.xft.serializers.ItemISerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@XnatPlugin(value = "claraPlugin", name = "XNAT Clara Development Plugin",
            dataModels = @XnatDataModel(value = ClaraTrainconfigBean.SCHEMA_ELEMENT_NAME,
                                        singular = "Training Configuration",
                                        plural = "Training Configurations",
                                        code = "CTC"),
            logConfigurationFile = "clara-plugin-logback.xml")
@ComponentScan({"org.nrg.xnatx.plugins.clara.preferences",
                "org.nrg.xnatx.plugins.clara.rest",
                "org.nrg.xnatx.plugins.clara.services.impl"})
@Slf4j
public class XnatClaraPlugin {
    // TODO: This is an adaptation of code in the xnat-web features/serialization branch. Once that's integrated into development, revert to using that instead.
    @Bean
    public Module serializerModule() throws IOException, ClassNotFoundException {
        log.debug("Setting ItemISerializer for all classes found in the package \"org.nrg.xdat.om\"");
        final SimpleModule    module     = new SimpleModule();
        final ItemISerializer serializer = new ItemISerializer();
        //noinspection RedundantTypeArguments
        Reflection.getClassesForPackage(OM_PACKAGE.getName()).stream()
                  .filter(BaseElement.class::isAssignableFrom)
                  .filter(clazz -> clazz.getPackage().equals(OM_PACKAGE))
                  .map(clazz -> clazz.<BaseElement>asSubclass(BaseElement.class))
                  .forEach(clazz -> {
                      log.trace("Assigned ItemISerializer to handle instances of: {}", clazz.getName());
                      module.addSerializer(clazz, serializer);
                  });
        return module;
    }

    private static final Package OM_PACKAGE = Package.getPackage("org.nrg.xdat.om");
}
