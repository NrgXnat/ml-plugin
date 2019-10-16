/*
 * xnatx-clara: org.nrg.xnatx.plugins.clara.XnatClaraPlugin
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.IOException;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.annotations.XnatDataModel;
import org.nrg.framework.annotations.XnatPlugin;
import org.nrg.framework.utilities.Reflection;
import org.nrg.xdat.base.BaseElement;
import org.nrg.xdat.bean.ClaraTrainconfigBean;
import org.nrg.xft.ItemI;
import org.nrg.xft.serializers.AbstractXftSerializer;
import org.nrg.xft.serializers.ItemISerializer;
import org.nrg.xft.serializers.SerializeWith;
import org.nrg.xft.serializers.Serializer;
import org.nrg.xft.serializers.XftSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@XnatPlugin(value = "claraPlugin", name = "XNAT Clara Development Plugin",
            dataModels = @XnatDataModel(value = ClaraTrainconfigBean.SCHEMA_ELEMENT_NAME,
                                        singular = "Training Configuration",
                                        plural = "Training Configurations",
                                        code = "CTC"),
            logConfigurationFile = "clara-plugin-logback.xml")
@ComponentScan({"org.nrg.xft.serializers",
                "org.nrg.xnatx.plugins.clara.preferences",
                "org.nrg.xnatx.plugins.clara.rest",
                "org.nrg.xnatx.plugins.clara.serializers",
                "org.nrg.xnatx.plugins.clara.services.impl"})
@Slf4j
public class XnatClaraPlugin {
    // TODO: This is an adaptation of code in the xnat-web features/serialization branch. Once that's integrated into development, revert to using that instead.
    @Bean
    public Module serializerModule(final List<XftSerializer> serializers) throws IOException, ClassNotFoundException {
        log.debug("Setting serializers (with default of ItemISerializer) for all classes found in the package \"org.nrg.xdat.om\"");
        final SimpleModule module = new SimpleModule();

        final Map<Class<? extends XftSerializer>, XftSerializer> serializerRegistry = serializers.stream().collect(Collectors.toMap(XftSerializer::getClass, Function.identity()));
        final Map<Class<?>, XftSerializer> serializableRegistry = serializers.stream()
                                                                             .filter(serializer -> serializer.getClass().isAnnotationPresent(Serializer.class))
                                                                             .flatMap(serializer -> Arrays.stream(serializer.getClass().getAnnotation(Serializer.class).appliesTo()).map(clazz -> new AbstractMap.SimpleEntry<>(clazz, serializer)))
                                                                             .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        final XftSerializer defaultSerializer = serializerRegistry.get(ItemISerializer.class);

        //noinspection RedundantTypeArguments
        Reflection.getClassesForPackage(OM_PACKAGE).stream()
                  .filter(BaseElement.class::isAssignableFrom)
                  .filter(clazz -> StringUtils.equals(OM_PACKAGE, clazz.getPackage().getName()))
                  .map(clazz -> clazz.<ItemI>asSubclass(ItemI.class))
                  .forEach(clazz -> {
                      final XftSerializer serializer;
                      if (clazz.isAnnotationPresent(SerializeWith.class) && serializerRegistry.containsKey(clazz.getAnnotation(SerializeWith.class).value())) {
                          final Class<? extends AbstractXftSerializer<?>> requested = clazz.getAnnotation(SerializeWith.class).value();
                          log.trace("Found cached serializer of type {} to handle instances of type: {}", requested.getName(), clazz.getName());
                          serializer = serializerRegistry.get(requested);
                      } else if (serializableRegistry.containsKey(clazz)) {
                          final XftSerializer registered = serializableRegistry.get(clazz);
                          log.trace("Found cached serializer of type {} to handle instances of type: {}", registered.getClass().getName(), clazz.getName());
                          serializer = registered;
                      } else {
                          log.warn("Didn't find a serializer configured specifically for type {}. Using default serializer instead.", clazz.getName());
                          serializer = defaultSerializer;
                      }
                      // TODO: Fix this but I don't have time for this right now.
                      //noinspection unchecked,rawtypes
                      module.addSerializer(clazz, (JsonSerializer) serializer);
                  });
        return module;
    }

    private static final String OM_PACKAGE = "org.nrg.xdat.om";
}
