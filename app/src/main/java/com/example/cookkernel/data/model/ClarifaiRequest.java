package com.example.cookkernel.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

 /**
 * @author Munther Moufeed
 */
public class ClarifaiRequest {
    @SerializedName("inputs")
    private List<Input> inputs;

    public ClarifaiRequest(List<Input> inputs) {
        this.inputs = inputs;
    }

    public static class Input {
        @SerializedName("data")
        private Data data;

        public Input(Data data) {
            this.data = data;
        }
    }

    public static class Data {
        @SerializedName("image")
        private Image image;

        public Data(Image image) {
            this.image = image;
        }
    }

    public static class Image {
        @SerializedName("base64")
        private String base64;

        public Image(String base64) {
            this.base64 = base64;
        }
    }
}
