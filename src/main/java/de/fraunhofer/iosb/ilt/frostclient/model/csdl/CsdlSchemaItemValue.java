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

import static de.fraunhofer.iosb.ilt.frostclient.model.csdl.CsdlItemAction.NAME_KIND_ACTION;
import static de.fraunhofer.iosb.ilt.frostclient.model.csdl.CsdlItemComplexType.NAME_KIND_COMPLEXTYPE;
import static de.fraunhofer.iosb.ilt.frostclient.model.csdl.CsdlItemEntityContainer.NAME_KIND_ENTITYCONTAINER;
import static de.fraunhofer.iosb.ilt.frostclient.model.csdl.CsdlItemEntityType.NAME_KIND_ENTITYTYPE;
import static de.fraunhofer.iosb.ilt.frostclient.model.csdl.CsdlItemTypeDefinition.NAME_KIND_TYPEDEFINITION;
import static de.fraunhofer.iosb.ilt.frostclient.model.csdl.CsdlPropertyEntity.NAME_KIND_ENTITYPROPERTY;
import static de.fraunhofer.iosb.ilt.frostclient.model.csdl.CsdlPropertyNavigation.NAME_KIND_NAVIGATIONPROPERTY;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.deser.std.StdDeserializer;

/**
 * A value holding a schema item. Wrapper used when deserialising schema items:
 * most schema items are represented by a single object holding a $Kind member,
 * but actions and functions are represented by an array of overloads. This
 * wrapper allows both forms.
 */
@JsonDeserialize(using = CsdlSchemaItemValue.ValueDeserializer.class)
public class CsdlSchemaItemValue {

    private static final Logger LOGGER = LoggerFactory.getLogger(CsdlSchemaItemValue.class.getName());

    public final CsdlSchemaItem item;

    public CsdlSchemaItemValue(CsdlSchemaItem item) {
        this.item = item;
    }

    public CsdlSchemaItem getItem() {
        return item;
    }

    public static class ValueDeserializer extends StdDeserializer<CsdlSchemaItemValue> {

        public ValueDeserializer() {
            super(CsdlSchemaItemValue.class);
        }

        @Override
        public CsdlSchemaItemValue deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
            JsonNode node = ctxt.readTree(parser);
            if (node.isArray()) {
                // An array of overloads: an action or function.
                CsdlItemAction action = new CsdlItemAction();
                for (JsonNode overloadNode : node) {
                    action.addOverload(ctxt.readTreeAsValue(overloadNode, CsdlItemAction.Overload.class));
                }
                return new CsdlSchemaItemValue(action);
            }
            final JsonNode kindNode = node.get("$Kind");
            final String kind = kindNode == null ? null : kindNode.asText();
            return new CsdlSchemaItemValue(valueForKind(ctxt, node, kind));
        }

        private CsdlSchemaItem valueForKind(DeserializationContext ctxt, JsonNode node, String kind) throws JacksonException {
            final String id = kind == null ? "" : kind;
            switch (id) {
                case NAME_KIND_ACTION:
                    // A single-object action; not the common CSDL JSON way, but tolerated.
                    CsdlItemAction action = new CsdlItemAction();
                    action.addOverload(ctxt.readTreeAsValue(node, CsdlItemAction.Overload.class));
                    return action;
                case NAME_KIND_COMPLEXTYPE:
                    return ctxt.readTreeAsValue(node, CsdlItemComplexType.class);
                case NAME_KIND_ENTITYCONTAINER:
                    return ctxt.readTreeAsValue(node, CsdlItemEntityContainer.class);
                case NAME_KIND_ENTITYTYPE:
                    return ctxt.readTreeAsValue(node, CsdlItemEntityType.class);
                case NAME_KIND_TYPEDEFINITION:
                    return ctxt.readTreeAsValue(node, CsdlItemTypeDefinition.class);
                case NAME_KIND_NAVIGATIONPROPERTY:
                    return ctxt.readTreeAsValue(node, CsdlPropertyNavigation.class);
                case NAME_KIND_ENTITYPROPERTY:
                case "":
                    return ctxt.readTreeAsValue(node, CsdlPropertyEntity.class);
                default:
                    LOGGER.debug("Unknown schema item kind: {}", kind);
                    return ctxt.readTreeAsValue(node, CsdlItemUnknown.class);
            }
        }

    }

}
