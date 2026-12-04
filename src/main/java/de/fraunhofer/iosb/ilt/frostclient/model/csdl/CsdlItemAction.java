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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An unbound Action in the CSDL document. Since an action can be overloaded, in
 * the CSDL JSON representation the action is an array of overload objects.
 */
public class CsdlItemAction extends CsdlSchemaItemAbstract {

    public static final String NAME_KIND_ACTION = "Action";

    public final List<Overload> overloads = new ArrayList<>();

    public CsdlItemAction() {
        super(NAME_KIND_ACTION);
    }

    public CsdlItemAction addOverload(Overload overload) {
        overloads.add(overload);
        return this;
    }

    @JsonValue
    public List<Overload> getOverloads() {
        return overloads;
    }

    @Override
    public void writeXml(String nameSpace, String name, Writer writer) throws IOException {
        for (Overload overload : overloads) {
            overload.writeXml(name, writer);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Overload {

        @JsonProperty("$Kind")
        public String kind = NAME_KIND_ACTION;

        @JsonProperty("$Parameter")
        public Map<String, Parameter> parameter = new LinkedHashMap<>();

        @JsonProperty("$ReturnType")
        public ReturnType returnType;

        public void writeXml(String name, Writer writer) throws IOException {
            writer.write("<Action Name=\"" + name + "\">");
            for (Map.Entry<String, Parameter> entry : parameter.entrySet()) {
                writer.write("<Parameter Name=\"" + entry.getKey() + "\" Type=\"" + entry.getValue().type + "\" />");
            }
            if (returnType != null) {
                writer.write("<ReturnType Type=\"" + returnType.getXmlType() + "\" />");
            }
            writer.write("</Action>");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Parameter {

        @JsonProperty("$Type")
        public String type;

        public Parameter() {
            // Empty by design.
        }

        public Parameter(String type) {
            this.type = type;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ReturnType {

        @JsonProperty("$Type")
        public String type;

        @JsonProperty("$Collection")
        public Boolean collection;

        public ReturnType() {
            // Empty by design.
        }

        public ReturnType(String type, boolean collection) {
            this.type = type;
            this.collection = collection;
        }

        public String getXmlType() {
            if (collection != null && collection) {
                return "Collection(" + type + ")";
            }
            return type;
        }
    }

}
