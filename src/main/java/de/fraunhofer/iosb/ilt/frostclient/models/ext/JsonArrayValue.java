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
package de.fraunhofer.iosb.ilt.frostclient.models.ext;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.fraunhofer.iosb.ilt.frostclient.exception.ServiceFailureException;
import de.fraunhofer.iosb.ilt.frostclient.model.Entity;
import de.fraunhofer.iosb.ilt.frostclient.model.property.NavigationPropertyEntity;
import de.fraunhofer.iosb.ilt.frostclient.models.CommonProperties;
import de.fraunhofer.iosb.ilt.frostclient.models.SensorThingsV20Core;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A single data block in a JsonArray request or response, as used by the
 * CreateObservations action of STA 2.0. The block holds the Datastream, the
 * structure of the data rows and the data rows themselves.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class JsonArrayValue {

    /**
     * The observation properties that can appear in a JsonArray.
     */
    public static enum JaArProperty {
        Id("id"),
        PhenomenonTime("phenomenonTime"),
        PhenomenonTimeStart("phenomenonTime/start"),
        PhenomenonTimeEnd("phenomenonTime/end"),
        Result("result"),
        ResultTime("resultTime"),
        ValidTime("validTime"),
        Properties("properties"),
        ProximateFeatureOfInterest("proximateFeatureOfInterest/@id");

        public final String name;

        private JaArProperty(String name) {
            this.name = name;
        }

    }

    /**
     * The set of properties used in a specific JsonArray.
     */
    public static class VisibleProperties {

        public final boolean id;
        public final boolean phenomenonTime;
        public final boolean phenomenonTimeStart;
        public final boolean phenomenonTimeEnd;
        public final boolean result;
        public final boolean resultTime;
        public final boolean validTime;
        public final boolean properties;
        public final boolean proximateFeatureOfInterest;

        public VisibleProperties() {
            this(false);
        }

        public VisibleProperties(boolean allValue) {
            id = allValue;
            phenomenonTime = allValue;
            phenomenonTimeStart = false;
            phenomenonTimeEnd = false;
            result = allValue;
            resultTime = allValue;
            validTime = allValue;
            properties = allValue;
            proximateFeatureOfInterest = allValue;
        }

        public VisibleProperties(Set<JaArProperty> select) {
            id = select.contains(JaArProperty.Id);
            phenomenonTime = select.contains(JaArProperty.PhenomenonTime);
            phenomenonTimeStart = select.contains(JaArProperty.PhenomenonTimeStart);
            phenomenonTimeEnd = select.contains(JaArProperty.PhenomenonTimeEnd);
            result = select.contains(JaArProperty.Result);
            resultTime = select.contains(JaArProperty.ResultTime);
            validTime = select.contains(JaArProperty.ValidTime);
            properties = select.contains(JaArProperty.Properties);
            proximateFeatureOfInterest = select.contains(JaArProperty.ProximateFeatureOfInterest);
        }

        public List<String> getStructure() {
            List<String> structure = new ArrayList<>();
            if (id) {
                structure.add(JaArProperty.Id.name);
            }
            if (phenomenonTime) {
                structure.add(JaArProperty.PhenomenonTime.name);
            }
            if (phenomenonTimeStart) {
                structure.add(JaArProperty.PhenomenonTimeStart.name);
            }
            if (phenomenonTimeEnd) {
                structure.add(JaArProperty.PhenomenonTimeEnd.name);
            }
            if (result) {
                structure.add(JaArProperty.Result.name);
            }
            if (resultTime) {
                structure.add(JaArProperty.ResultTime.name);
            }
            if (validTime) {
                structure.add(JaArProperty.ValidTime.name);
            }
            if (properties) {
                structure.add(JaArProperty.Properties.name);
            }
            if (proximateFeatureOfInterest) {
                structure.add(JaArProperty.ProximateFeatureOfInterest.name);
            }
            return structure;
        }

        public List<Object> fromObservation(Entity o) {
            List<Object> value = new ArrayList<>();
            if (id) {
                value.add(o.getProperty(CommonProperties.EP_ID));
            }
            if (phenomenonTime) {
                value.add(o.getProperty(SensorThingsV20Core.EP_PHENOMENONTIME));
            }
            if (phenomenonTimeStart) {
                value.add(phenomenonTimePart(o.getProperty(SensorThingsV20Core.EP_PHENOMENONTIME), true));
            }
            if (phenomenonTimeEnd) {
                value.add(phenomenonTimePart(o.getProperty(SensorThingsV20Core.EP_PHENOMENONTIME), false));
            }
            if (result) {
                value.add(o.getProperty(SensorThingsV20Core.EP_RESULT));
            }
            if (resultTime) {
                value.add(o.getProperty(SensorThingsV20Core.EP_RESULTTIME));
            }
            if (validTime) {
                value.add(o.getProperty(SensorThingsV20Core.EP_VALIDTIME));
            }
            if (properties) {
                value.add(o.getProperty(CommonProperties.EP_PROPERTIES));
            }
            if (proximateFeatureOfInterest) {
                value.add(proximateFoiLink(o));
            }
            return value;
        }

        private static Object phenomenonTimePart(TimeValue pt, boolean start) {
            if (pt == null) {
                return null;
            }
            if (pt.isInterval()) {
                return start ? pt.getInterval().getStart() : pt.getInterval().getEnd();
            }
            if (pt.isInstant()) {
                return pt.getInstant().getDateTime();
            }
            return null;
        }

        private static Object proximateFoiLink(Entity o) {
            try {
                NavigationPropertyEntity npFoI = o.getType().getNavigationPropertyEntity("ProximateFeatureOfInterest");
                Entity foi = o.getProperty(npFoI, false);
                if (foi == null) {
                    return null;
                }
                return foi.getSelfLink(false);
            } catch (ServiceFailureException ex) {
                return null;
            }
        }

    }

    @JsonProperty("Datastream")
    private Entity datastream;

    @JsonProperty("structure")
    private List<String> structure;

    @JsonProperty("value")
    private List<List<Object>> value = new ArrayList<>();

    @JsonIgnore
    private VisibleProperties visibleProperties;

    @JsonIgnore
    private List<Entity> observations = new ArrayList<>();

    public JsonArrayValue() {
        this.visibleProperties = new VisibleProperties(true);
        this.structure = visibleProperties.getStructure();
    }

    public JsonArrayValue(Entity datastream, Set<JaArProperty> properties) {
        setDatastream(datastream);
        this.visibleProperties = new VisibleProperties(properties);
        this.structure = visibleProperties.getStructure();
    }

    /**
     * Create a JsonArrayValue with a custom structure, allowing any column
     * defined by the STA 2.0 standard, including property-sub-path columns
     * like "properties/quality/flag". Rows for custom structures must be
     * added with {@link #addRow(java.lang.Object...)}.
     *
     * @param datastream The Datastream to create Observations for.
     * @param structure The custom structure of the data rows.
     */
    public JsonArrayValue(Entity datastream, List<String> structure) {
        setDatastream(datastream);
        this.structure = structure;
    }

    @JsonProperty("Datastream")
    public Entity getDatastream() {
        return datastream;
    }

    /**
     * Set the Datastream for the Observations in this JsonArrayValue. The
     * Datastream must already exist on the server.
     *
     * @param datastream The Datastream to set.
     */
    public void setDatastream(Entity datastream) {
        if (!"Datastream".equals(datastream.getType().name)) {
            throw new IllegalArgumentException("Expected a Datastream, but got a " + datastream.getType().name + ".");
        }
        this.datastream = datastream.withOnlyPk();
    }

    @JsonProperty("structure")
    public List<String> getStructure() {
        return structure;
    }

    /**
     * Set the structure to transmit. Throws IllegalStateException when
     * observations have already been added. If a custom structure is set,
     * the custom structure is lost; use
     * {@link #setStructure(java.util.Set)} only on JsonArrayValues created
     * with a Set of {@link JaArProperty}.
     *
     * @param properties The properties to put in the structure.
     */
    public void setStructure(Set<JaArProperty> properties) {
        if (!value.isEmpty()) {
            throw new IllegalStateException("Can not change the structure after adding Observations.");
        }
        visibleProperties = new VisibleProperties(properties);
        structure = visibleProperties.getStructure();
    }

    /**
     * Add an observation to this JsonArray. The Datastream of the Observation
     * is ignored, the Datastream of this JsonArrayValue is used.
     *
     * @param o The Observation to add.
     */
    public void addObservation(Entity o) {
        if (visibleProperties == null) {
            throw new IllegalStateException("Can not add entities to a JsonArrayValue with a custom structure; use addRow.");
        }
        value.add(visibleProperties.fromObservation(o));
        observations.add(o);
    }

    /**
     * Add a row of values to this JsonArray. The cells of the row must match
     * the custom structure of this JsonArrayValue, both in count and in type.
     *
     * @param cells The values of the row to add.
     */
    public void addRow(Object... cells) {
        value.add(Arrays.asList(cells));
    }

    @JsonIgnore
    public List<Entity> getObservations() {
        return observations;
    }

    @JsonProperty("value")
    public List<List<Object>> getValue() {
        return value;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 29 * hash + Objects.hashCode(this.datastream);
        hash = 29 * hash + Objects.hashCode(this.structure);
        hash = 29 * hash + Objects.hashCode(this.value);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final JsonArrayValue other = (JsonArrayValue) obj;
        if (!Objects.equals(this.datastream, other.datastream)) {
            return false;
        }
        if (!Objects.equals(this.structure, other.structure)) {
            return false;
        }
        return Objects.equals(this.value, other.value);
    }

    /**
     * Helper for generating a key for a JsonArray for a given Observation.
     * The Observation must have a Datastream that already exists in the
     * server (has an id).
     *
     * @param observation the observation to generate a key for.
     * @return a key to use for the JsonArray for the Observation.
     */
    public static String jsonArrayKeyFor(Entity observation) {
        Entity ds = null;
        try {
            NavigationPropertyEntity npDatastream = observation.getType().getNavigationPropertyEntity("Datastream");
            ds = observation.getProperty(npDatastream, false);
        } catch (ServiceFailureException ex) {
            // No Datastream.
        }
        if (ds == null) {
            throw new IllegalArgumentException("Observation must have a Datastream.");
        }
        return "ds-" + ds.getPrimaryKeyValues().toString();
    }
}
