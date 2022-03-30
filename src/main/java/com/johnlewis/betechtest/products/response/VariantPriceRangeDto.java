package com.johnlewis.betechtest.products.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VariantPriceRangeDto {

    private Display display;
    private List<ReductionHistoryDto> reductionHistory;

    public Display getDisplay() {
        return display;
    }

    public void setDisplay(Display display) {
        this.display = display;
    }

    public List<ReductionHistoryDto> getReductionHistory() {
        return reductionHistory;
    }

    public void setReductionHistory(List<ReductionHistoryDto> reductionHistory) {
        this.reductionHistory = reductionHistory;
    }

    @Override
    public String toString() {
        return "VariantPriceRangeDto{" +
                "display=" + display +
                ", reductionHistory=" + reductionHistory +
                '}';
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Display {

        private String max;
        private String min;

        public Display() {
        }

        public Display(String max, String min) {
            this.max = max;
            this.min = min;
        }

        public String getMax() {
            return max;
        }

        public void setMax(String max) {
            this.max = max;
        }

        public String getMin() {
            return min;
        }

        public void setMin(String min) {
            this.min = min;
        }

        @Override
        public String toString() {
            return "Display{" +
                    "max='" + max + '\'' +
                    ", min='" + min + '\'' +
                    '}';
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ReductionHistoryDto {

        private int chronology;
        private Display display;

        public ReductionHistoryDto() {
        }

        public ReductionHistoryDto(Display display) {
            this.chronology = 0;
            this.display = display;
        }

        public ReductionHistoryDto(int chronology, Display display) {
            this.chronology = chronology;
            this.display = display;
        }

        public int getChronology() {
            return chronology;
        }

        public void setChronology(int chronology) {
            this.chronology = chronology;
        }

        public Display getDisplay() {
            return display;
        }

        public void setDisplay(Display display) {
            this.display = display;
        }

        @Override
        public String toString() {
            return "ReductionHistory{" +
                    "chronology=" + chronology +
                    ", display=" + display +
                    '}';
        }
    }
}
