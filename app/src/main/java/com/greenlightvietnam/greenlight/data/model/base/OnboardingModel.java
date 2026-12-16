package com.greenlightvietnam.greenlight.data.model.base;

public final class OnboardingModel {
    public String title;
    public String description;
    public String textBtn;
    public int image;

    public OnboardingModel(String title, String description, String textBtn, int image) {
        this.title = title;
        this.description = description;
        this.textBtn = textBtn;
        this.image = image;
    }
}
