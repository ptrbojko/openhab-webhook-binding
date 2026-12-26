/**
 * Copyright (c) 2010-2021 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.openhab.binding.webhook.internal.httprequest;

import java.io.BufferedReader;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.google.gson.Gson;

import org.eclipse.jdt.annotation.Nullable;

/**
 * @author Piotr Bojko - Initial contribution
 */
public class HttpRequestBodyWrapper {
    private final Supplier<BufferedReader> bodyReaderSupplier;
    private @Nullable String cachedString;
    private @Nullable Map<String, Object> cachedJson;

    public HttpRequestBodyWrapper(Supplier<BufferedReader> bodyReaderSupplier) {
        this.bodyReaderSupplier = bodyReaderSupplier;
    }

    public String getText() {
        String result = cachedString;
        if (result == null) {
            result = bodyReaderSupplier.get().lines().collect(Collectors.joining(System.lineSeparator()));
            cachedString = result;
        }
        return result;
    }

    public Map<String, Object> getJson() {
        Map<String, Object> result = cachedJson;
        if (result == null) {
            Gson gson = new Gson();
            result = Objects.requireNonNull(gson.<Map<String, Object>> fromJson(getText(), Map.class));
            cachedJson = result;
        }
        return result;
    }
}
