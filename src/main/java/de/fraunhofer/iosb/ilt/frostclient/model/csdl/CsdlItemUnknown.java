/*
 * Copyright (C) 2024 Fraunhofer Institut IOSB, Fraunhoferstr. 1, D 76131
 * Karlsruhe, Germany.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package de.fraunhofer.iosb.ilt.frostclient.model.csdl;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.IOException;
import java.io.Writer;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A schema item with an unknown kind. Holds the kind and all other members, so
 * unknown items do not break parsing of the metadata document, and are
 * preserved when re-serialising.
 */
public class CsdlItemUnknown implements CsdlSchemaItem {

    @JsonProperty("$Kind")
    public String kind;

    @JsonAnyGetter
    @JsonAnySetter
    public Map<String, Object> extras = new LinkedHashMap<>();

    @JsonIgnore
    private CsdlDocument document;
    @JsonIgnore
    private CsdlSchema schema;

    public CsdlItemUnknown() {
        // Empty by design.
    }

    public CsdlItemUnknown(String kind) {
        this.kind = kind;
    }

    @Override
    public String getKind() {
        return kind;
    }

    @Override
    public CsdlDocument getDocument() {
        return document;
    }

    @Override
    public void setDocument(CsdlDocument document) {
        this.document = document;
    }

    @Override
    public CsdlSchema getSchema() {
        return schema;
    }

    @Override
    public void setSchema(CsdlSchema schema) {
        this.schema = schema;
    }

    @Override
    public void writeXml(String nameSpace, String name, Writer writer) throws IOException {
        writer.write("<!-- Unknown schema item " + name + " of kind " + kind + " -->");
    }

}
