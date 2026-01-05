package com.example.cookkernel.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

 /**
 * @author Munther Moufeed
 */
public class ClarifaiResponse {
    @SerializedName("outputs")
    private List<Output> outputs;

    public List<Output> getOutputs() {
        return outputs;
    }

    public static class Output {
        @SerializedName("data")
        private Data data;

        public Data getData() {
            return data;
        }
    }

    public static class Data {
        @SerializedName("concepts")
        private List<Concept> concepts;

        public List<Concept> getConcepts() {
            return concepts;
        }
    }

    public static class Concept {
        @SerializedName("name")
        private String name;

        @SerializedName("value")
        private double value;

        public String getName() {
            return name;
        }

        public double getValue() {
            return value;
        }
    }
}
