/*
 * xnatx-clara: org.nrg.xft.serializers.XftCustomSerializer
 * XNAT http://www.xnat.org
 * Copyright (c) 2019, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xft.serializers;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;


import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Documented
@Target({TYPE, FIELD, METHOD})
@Retention(RUNTIME)
public @interface SerializeWith {
    Class<? extends AbstractXftSerializer<?>> value();
}
