/*
 * xnatx-clara: org.nrg.xft.serializers.ItemISerializer
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xft.serializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.services.SerializerService;
import org.nrg.xft.ItemI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ItemISerializer extends AbstractXftSerializer<ItemI> {
    @Autowired
    public ItemISerializer(final SerializerService serializer) {
        super(serializer.getObjectMapper());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void serializeImpl(final ItemI element, final JsonGenerator generator, final SerializerProvider provider) throws IOException {
        // TODO: Add a way to have a reasonable way of sorting properties by name in terms of importance, e.g. ID, label, project, things like that should float to the top.
        final Map<String, Object> properties = getItemPropertiesFromHierarchy(element);
        for (final String property : properties.keySet()) {
            final Object value = properties.get(property);
            writeField(generator, property, value);
        }
    }
}
