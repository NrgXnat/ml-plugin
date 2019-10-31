/*
 * GENERATED FILE
 * Created on Mon Oct 21 21:40:20 CDT 2019
 *
 */

package org.nrg.xdat.om.base;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.services.SerializerService;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.om.base.auto.AutoClaraAbstractclaraconfig;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;
import org.nrg.xnatx.plugins.clara.preferences.ClaraResources;

/**
 * Override of generated implementation of this class to provide JSON conversion methods.
 **/
public abstract class BaseClaraAbstractclaraconfig extends AutoClaraAbstractclaraconfig {
    public BaseClaraAbstractclaraconfig(final ItemI item) {
        super(item);
        _mapper = XDAT.getContextService().getBean(SerializerService.class).getObjectMapper();
        _resources = XDAT.getContextService().getBean(ClaraResources.class);
    }

    public BaseClaraAbstractclaraconfig(final UserI user) {
        super(user);
        _mapper = XDAT.getContextService().getBean(SerializerService.class).getObjectMapper();
        _resources = XDAT.getContextService().getBean(ClaraResources.class);
    }

    /**
     * @deprecated Use {@link #BaseClaraAbstractclaraconfig(UserI user)}.
     */
    @SuppressWarnings("DeprecatedIsStillUsed")
    @Deprecated
    public BaseClaraAbstractclaraconfig() {
        _mapper = XDAT.getContextService().getBean(SerializerService.class).getObjectMapper();
        _resources = XDAT.getContextService().getBean(ClaraResources.class);
    }

    public BaseClaraAbstractclaraconfig(final Hashtable properties, final UserI user) {
        super(properties, user);
        _mapper = XDAT.getContextService().getBean(SerializerService.class).getObjectMapper();
        _resources = XDAT.getContextService().getBean(ClaraResources.class);
    }

    @Override
    public void setConfiguration(final String configuration) {
        super.setConfiguration(configuration);
        getDocumentContext();
    }

    public JsonNode getJsonConfiguration() {
        try {
            return StringUtils.isNotBlank(getConfiguration()) ? _mapper.readTree(getConfiguration()) : null;
        } catch (IOException e) {
            throw new ClaraException(e);
        }
    }

    public void setJsonConfiguration(final JsonNode node) {
        try {
            setConfiguration(_mapper.writeValueAsString(node));
        } catch (JsonProcessingException e) {
            throw new ClaraException(e);
        }
    }

    public List<String> getParameterPaths() {
        return Arrays.asList(StringUtils.split(StringUtils.defaultIfBlank(getParameterizable(), ""), ", "));
    }

    public void setParameterPaths(final List<String> paths) {
        setParameterizable(StringUtils.join(paths, ", "));
    }

    public Map<String, Map<String, String>> getParameterValues() {
        return getParameterPaths().stream().collect(Collectors.toMap(Function.identity(), this::getMap));
    }

    public DocumentContext getDocumentContext() {
        if (_context == null) {
            _context = JsonPath.parse(getConfiguration());
        }
        return _context;
    }

    private Map<String, String> getMap(final String path) {
        final Map<String, String> values = new HashMap<>();
        values.put("display", _resources.getMessage("training.attributes." + path));
        values.put("default", _mapper.convertValue(getDocumentContext().read(path), JsonNode.class).toString());
        return values;
    }

    private final ObjectMapper   _mapper;
    private final ClaraResources _resources;

    private DocumentContext _context;
}
