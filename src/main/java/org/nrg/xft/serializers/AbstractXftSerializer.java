/*
 * xnatx-clara: org.nrg.xft.serializers.AbstractXftSerializer
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xft.serializers;

import static lombok.AccessLevel.PROTECTED;


import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;
import org.nrg.xdat.model.ClaraArgsI;
import org.nrg.xft.ItemI;
import org.nrg.xft.XFTItem;

@Getter(PROTECTED)
@Accessors(prefix = "_")
@Slf4j
public abstract class AbstractXftSerializer<T extends ItemI> extends JsonSerializer<T> implements XftSerializer {
    protected AbstractXftSerializer(final ObjectMapper mapper) {
        _mapper = mapper;
    }

    protected abstract void serializeImpl(final T item, final JsonGenerator generator, final SerializerProvider provider) throws IOException;

    /**
     * {@inheritDoc}
     */
    @Override
    public void serialize(final T item, final JsonGenerator generator, final SerializerProvider provider) throws IOException {
        preSerialize(item, generator, provider);

        serializeImpl(item, generator, provider);

        postSerialize(item, generator, provider);
    }

    @SuppressWarnings("unused")
    protected void preSerialize(final T item, final JsonGenerator generator, final SerializerProvider provider) throws IOException {
        if (log.isDebugEnabled()) {
            final Class<? extends ItemI> itemClass = item.getClass();
            log.debug("Now serializing an instance of {}: {}", itemClass.getName(), displayClassMethods(itemClass));
        }

        startObject(generator);
    }

    @SuppressWarnings("unused")
    protected void postSerialize(final T item, final JsonGenerator generator, final SerializerProvider provider) throws IOException {
        endObject(generator);
    }

    protected void startObject(final JsonGenerator generator) throws IOException {
        startObject(generator, null);
    }

    protected void startObject(final JsonGenerator generator, final String name) throws IOException {
        if (StringUtils.isBlank(name)) {
            generator.writeStartObject();
        } else {
            generator.writeObjectFieldStart(name);
        }
    }

    protected void endObject(final JsonGenerator generator) throws IOException {
        generator.writeEndObject();
    }

    protected void writeField(final JsonGenerator generator, final String property, final Object value) throws IOException {
        final Class<?> valueClass = value.getClass();
        if (valueClass.equals(String.class)) {
            generator.writeStringField(property, (String) value);
        } else if (NUMBERS.contains(valueClass)) {
            if (valueClass.equals(Integer.class)) {
                generator.writeNumberField(property, (Integer) value);
            } else if (valueClass.equals(Long.class)) {
                generator.writeNumberField(property, (Long) value);
            } else if (valueClass.equals(Float.class)) {
                generator.writeNumberField(property, (Float) value);
            } else if (valueClass.equals(Double.class)) {
                generator.writeNumberField(property, (Double) value);
            } else if (valueClass.equals(BigDecimal.class)) {
                generator.writeNumberField(property, (BigDecimal) value);
            }
        } else if (List.class.isAssignableFrom(valueClass)) {
            generator.writeArrayFieldStart(property);
            //noinspection rawtypes
            for (final Object item : (List) value) {
                generator.writeObject(item);
            }
            generator.writeEndArray();
        } else {
            log.debug("Serializing property \"{}\": this makes me nervous because I don't know what it is: {}", property, valueClass.getName());
            generator.writeObjectField(property, value);
        }
    }

    protected Map<String, Object> getItemPropertiesFromHierarchy(final ItemI element) {
        @SuppressWarnings("rawtypes") final Hashtable props      = element.getProps();
        final Map<String, Object>                     properties = new HashMap<>();
        for (final Object object : props.keySet()) {
            final Object value = props.get(object);
            if (value == null) {
                continue;
            }
            final Class<?> valueClass = value.getClass();
            final String   property   = (String) object;
            if (ItemI.class.isAssignableFrom(valueClass)) {
                final String localName = ((XFTItem) value).getXSIType().split(":")[1];
                if (StringUtils.equalsIgnoreCase(property, localName + "_" + localName)) {
                    properties.putAll(getItemPropertiesFromHierarchy((ItemI) value));
                } else if (StringUtils.endsWithIgnoreCase(property, "_" + localName)) {
                    log.debug("Filtering out metadata or history reference: {}", property);
                }
                continue;
            }
            properties.put(property, value);
        }
        return properties;
    }

    protected void writeArgsSection(final JsonGenerator generator, final String name, final List<ClaraArgsI> args) throws IOException {
        generator.writeArrayFieldStart(name);
        for (final ClaraArgsI arg : args) {
            writeArgsSection(generator, null, arg);
        }
    }

    protected void writeArgsSection(final JsonGenerator generator, final String name, final ClaraArgsI args) throws IOException {
        startObject(generator, name);
        writeNonBlankField(generator, "name", args.getName());
        writeNonBlankField(generator, "path", args.getPath());
        writeArgs(generator, args.getArgs());
        endObject(generator);
    }

    protected void writeNonBlankField(final JsonGenerator generator, final String property, final Object value) throws IOException {
        if (value != null && (!(value instanceof String) || StringUtils.isNotBlank((String) value))) {
            writeField(generator, property, value);
        }
    }

    protected void writeNonNullField(final JsonGenerator generator, final String property, final Object value) throws IOException {
        if (value != null) {
            writeField(generator, property, value);
        }
    }

    protected void writeArgs(final JsonGenerator generator, final String args) throws IOException {
        generator.writeObjectField("args", getMapper().readValue(args, TYPE_REF_MAP_STRING_OBJECT));
    }

    private String displayClassMethods(final Class<?> clazz) {
        final StringWriter buffer = new StringWriter();
        try (final PrintWriter writer = new PrintWriter(buffer)) {
            displayClassMethods(clazz, writer, 0);
        }
        return buffer.toString();
    }

    private void displayClassMethods(final Class<?> clazz, final PrintWriter writer, final int level) {
        if (clazz == null) {
            return;
        }
        final String indent = getIndent(level);
        writer.println(indent + "Class: " + clazz.getName());
        writer.println(indent + " Methods:");
        final Map<String, Field> fields = Arrays.stream(clazz.getDeclaredFields()).filter(field -> {
            final int modifiers = field.getModifiers();
            return Modifier.isPublic(modifiers) && !Modifier.isStatic(modifiers);
        }).collect(Collectors.toMap(Field::getName, Function.identity()));
        for (final String display : Arrays.stream(clazz.getDeclaredMethods()).filter(this::isPublicGetterMethod).map(this::displayMethod).collect(Collectors.toList())) {
            if (!fields.isEmpty()) {
                for (final String stripped : getFieldVariants(display)) {
                    fields.remove(stripped);
                }
            }
            writer.println(indent + " * " + display);
        }
        if (!fields.isEmpty()) {
            writer.println(indent + " Fields without getters:");
            for (final String field : fields.keySet()) {
                writer.println(indent + " * " + field + " (" + fields.get(field).getType().getName());
            }
        }
        writer.println();
        displayClassMethods(clazz.getSuperclass(), writer, level + 1);
    }

    private List<String> getFieldVariants(final String display) {
        final String noPrefix      = RegExUtils.removePattern(display, "^(get|is)");
        final String uncapitalized = StringUtils.uncapitalize(noPrefix);
        return Arrays.asList(uncapitalized, "_" + uncapitalized, noPrefix, "_" + noPrefix);
    }

    private String getIndent(final int level) {
        final StringBuilder builder = new StringBuilder();
        for (int index = 0; index < level; index++) {
            builder.append("  ");
        }
        return builder.toString();
    }

    private String displayMethod(final Method method) {
        return String.format("%s %s %s(%s)", Modifier.toString(method.getModifiers()), method.getReturnType().getName(), method.getName(), displayParameters(method.getParameterTypes()));
    }

    private String displayParameters(final Class<?>[] parameterTypes) {
        return parameterTypes.length == 0 ? "" : Arrays.stream(parameterTypes).map(Class::getName).collect(Collectors.joining(", "));
    }

    private boolean isPublicGetterMethod(final Method method) {
        final int modifiers = method.getModifiers();
        return method.getParameterTypes().length == 0 && Modifier.isPublic(modifiers) && !Modifier.isStatic(modifiers) && StringUtils.startsWithAny(method.getName(), "get", "is");
    }

    private static final List<Class<? extends Number>>          NUMBERS                    = Arrays.asList(Integer.class, Long.class, Float.class, Double.class, BigDecimal.class);
    private static final TypeReference<HashMap<String, Object>> TYPE_REF_MAP_STRING_OBJECT = new TypeReference<HashMap<String, Object>>() {};

    private final ObjectMapper _mapper;
}
