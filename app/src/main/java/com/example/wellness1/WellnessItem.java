package com.example.wellness1;

public class WellnessItem {
    private String icon;
    private String title;
    private String subtitle;

    public WellnessItem(String icon, String title, String subtitle) {
        this.icon = icon;
        this.title = title;
        this.subtitle = subtitle;
    }

    public String getIcon() {
        return icon;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }
}
