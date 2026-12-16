package com.greenlightvietnam.greenlight.ui.home.adapter;

import com.greenlightvietnam.greenlight.R;

public enum HomeBanner {
    REFERRALS("Lan tỏa càng nhiều\nƯu đãi càng lớn", "Lan tỏa ngay", R.drawable.banner_home, 0),
    PROJECTS("Chọn nơi bạn muốn\ntrồng cây", "Khám phá dự án", R.drawable.shape_banner_home_1, R.drawable.ic_project),
    ESTIMATE("Ước tính lợi nhuận\ntrước khi chọn gói", "Tính thử", R.drawable.shape_banner_home_2, R.drawable.ic_profit),
    FOREST("Theo dõi cây đã trồng", "Khu rừng của tôi", R.drawable.shape_banner_home_3, R.drawable.ic_my_forest_tree);

    public final String title;
    public final String button;
    public final int background;
    public final int icon;

    HomeBanner(String title, String button, int background, int icon) {
        this.title = title;
        this.button = button;
        this.background = background;
        this.icon = icon;
    }
}
