package com.greenlightvietnam.greenlight.data.rest;

import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.data.model.home.NewsDetailModel;
import com.greenlightvietnam.greenlight.data.model.home.NewsModel;
import com.greenlightvietnam.greenlight.data.model.home.QuestionModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class HomeGuideContent {
    private static final class Article {
        private final String id;
        private final String title;
        private final String description;
        private final String illustration;
        private final List<String> paragraphs;

        Article(String id, String title, String description, String illustration, List<String> paragraphs) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.illustration = illustration;
            this.paragraphs = paragraphs;
        }

        String image() {
            return "android.resource://" + BuildConfig.APPLICATION_ID + "/drawable/" + illustration;
        }
    }

    private static final List<Article> ARTICLES = Arrays.asList(
        new Article("guide-first-tree", "Trồng cây đầu tiên cùng GreenLight",
            "Chọn dự án, loài cây và gói phù hợp để bắt đầu.", "image_home_banner_1", Arrays.asList(
                "Vào Khu vực để xem các dự án đang mở. Mở một dự án để đọc thông tin về khu vực và chọn gói phù hợp.",
                "Chọn loài cây, số lượng rồi xem lại giá trước khi xác nhận thanh toán mô phỏng. Bạn có thể theo dõi đơn trong Lịch sử tài trợ."
            )),
        new Article("guide-pack-prices", "Cách đọc giá gói cây",
            "Cùng một gói có thể có giá khác nhau tùy loài cây bạn chọn.", "image_home_banner_2", Arrays.asList(
                "Giá trước giảm được tính bằng đơn giá của loài cây nhân với số cây trong gói. Mức giảm của gói được trừ vào giá này.",
                "Nếu chọn nhiều gói, hãy kiểm tra số lượng và tổng tiền trên màn hình xác nhận trước khi tiếp tục."
            )),
        new Article("guide-after-payment", "Theo dõi đơn sau thanh toán",
            "Xem trạng thái, lý do từ chối và chứng chỉ trong app.", "image_home_banner_3", Arrays.asList(
                "Sau khi thanh toán, đơn chuyển sang Chờ duyệt. Mở chuông trên trang chủ hoặc Lịch sử tài trợ để theo dõi trạng thái.",
                "Khi đơn hoàn tất, bạn có thể xem gói cây trong Khu rừng của tôi. Mở chi tiết đơn để xem chứng chỉ mẫu nếu có."
            ))
    );

    private static final List<QuestionModel.Data> QUESTIONS = Arrays.asList(
        new QuestionModel.Data("<p>Vào Khu vực, chọn dự án đang mở, rồi chọn loài cây và gói muốn đăng ký.</p>",
            "guide-faq-start", "Tôi bắt đầu trồng cây ở đâu?"),
        new QuestionModel.Data("<p>Mở Danh sách đăng ký trong Lịch sử tài trợ hoặc nhấn chuông Thông báo trên trang chủ.</p>",
            "guide-faq-status", "Tôi xem trạng thái đơn ở đâu?"),
        new QuestionModel.Data("<p>Trong bản mô phỏng, khi đơn đã thanh toán bị từ chối, tiền được hoàn vào ví. Lý do từ chối có trong chi tiết đơn.</p>",
            "guide-faq-refund", "Đơn bị từ chối có được hoàn tiền không?"),
        new QuestionModel.Data("<p>Chứng chỉ mẫu có thể mở từ chi tiết đơn đủ điều kiện hoặc từ mục Khu rừng của tôi sau khi đơn hoàn tất.</p>",
            "guide-faq-cert", "Tôi mở chứng chỉ ở đâu?")
    );

    private HomeGuideContent() {
    }

    static List<NewsModel.Data> news() {
        List<NewsModel.Data> items = new ArrayList<>();
        for (Article article : ARTICLES) {
            items.add(new NewsModel.Data(article.id, "", article.description, article.id,
                    article.image(), article.title));
        }
        return items;
    }

    static List<QuestionModel.Data> questions() {
        return QUESTIONS;
    }

    static NewsDetailModel article(String id) {
        for (Article article : ARTICLES) {
            if (article.id.equals(id)) {
                StringBuilder body = new StringBuilder();
                for (String paragraph : article.paragraphs) {
                    body.append("<p>").append(paragraph).append("</p>");
                }
                return new NewsDetailModel(new NewsDetailModel.Data(0, article.id, body.toString(), "",
                        article.description, article.image(), article.title, ""), Collections.emptyList());
            }
        }
        return null;
    }
}
