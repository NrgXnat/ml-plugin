/*
 * GENERATED FILE
 * Created on Mon Oct 21 21:40:20 CDT 2019
 *
 */

package org.nrg.xdat.om.base;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Hashtable;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.services.SerializerService;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.om.base.auto.AutoClaraAbstractclaraconfig;
import org.nrg.xft.ItemI;
import org.nrg.xft.security.UserI;
import org.nrg.xnatx.plugins.clara.exceptions.ClaraException;

/**
 * Override of generated implementation of this class to provide JSON conversion methods.
 **/
public abstract class BaseClaraAbstractclaraconfig extends AutoClaraAbstractclaraconfig {
    public BaseClaraAbstractclaraconfig(final ItemI item) {
        super(item);
        _mapper = XDAT.getContextService().getBean(SerializerService.class).getObjectMapper();
    }

    public BaseClaraAbstractclaraconfig(final UserI user) {
        super(user);
        _mapper = XDAT.getContextService().getBean(SerializerService.class).getObjectMapper();
    }

    /**
     * @deprecated Use {@link #BaseClaraAbstractclaraconfig(UserI user)}.
     */
    @SuppressWarnings("DeprecatedIsStillUsed")
    @Deprecated
    public BaseClaraAbstractclaraconfig() {
        _mapper = XDAT.getContextService().getBean(SerializerService.class).getObjectMapper();
    }

    public BaseClaraAbstractclaraconfig(final Hashtable properties, final UserI user) {
        super(properties, user);
        _mapper = XDAT.getContextService().getBean(SerializerService.class).getObjectMapper();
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

    private final ObjectMapper _mapper;
}
