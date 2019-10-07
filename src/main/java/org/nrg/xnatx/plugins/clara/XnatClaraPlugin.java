/*
 * xnatx-clara-plugin: org.nrg.xnat.plugins.clara.XnatClaraPlugin
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnatx.plugins.clara;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.common.base.Function;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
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
        final List<Class<? extends BaseElement>> classes = Lists.newArrayList(Iterables.transform(Iterables.filter(Reflection.getClassesForPackage(OM_PACKAGE.getName()), Predicates.and(Predicates.subtypeOf(BaseElement.class), IS_PRIMARY_OM)), new Function<Class<?>, Class<? extends BaseElement>>() {
            @Override
            public Class<? extends BaseElement> apply(final Class<?> clazz) {
                return clazz.asSubclass(BaseElement.class);
            }
        }));

        // TODO: These may not be necessary...
        // classes.addAll(Reflection.getClassesForPackage("org.nrg.xdat.om.base"));
        // classes.addAll(Reflection.getClassesForPackage("org.nrg.xdat.om.base.auto"));

        log.debug("Setting XdatOmSerializer for {} classes found in the package \"org.nrg.xdat.om\"", classes.size());
        final SimpleModule    module     = new SimpleModule();
        final ItemISerializer serializer = new ItemISerializer();
        for (final Class<? extends BaseElement> clazz : classes) {
            log.trace("Assigned XdatOmSerializer to handle instances of: {}", clazz.getName());
            module.addSerializer(clazz, serializer);
        }
        return module;
    }

    private static final Package             OM_PACKAGE    = Package.getPackage("org.nrg.xdat.om");
    private static final Predicate<Class<?>> IS_PRIMARY_OM = new Predicate<Class<?>>() {
        @Override
        public boolean apply(final Class<?> clazz) {
            return clazz.getPackage().equals(OM_PACKAGE);
        }
    };
}
