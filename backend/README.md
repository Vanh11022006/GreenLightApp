# GreenLight Backend

Spring Boot 3.5, Java 21 và PostgreSQL 17. API giữ các đường dẫn và tên trường mà Android đang dùng. Flyway tạo bảng khi máy chủ khởi động. Docker Compose bật tài khoản và OTP mô phỏng dành cho môi trường demo.

## Chạy máy chủ

Từ thư mục gốc dự án, mở Docker Desktop và chạy:

```powershell
docker compose -f backend/compose.yaml up --build -d
docker compose -f backend/compose.yaml logs -f api
Invoke-RestMethod http://localhost:8080/api/health
```

Có thể đặt biến `GREENLIGHT_PORT` nếu cổng 8080 đang được dùng. Dữ liệu PostgreSQL nằm trên volume `greenlight-db` và được giữ khi chạy `docker compose down`. Nếu đã có Gradle, Java 21 và PostgreSQL cục bộ, chạy bằng `gradle -p backend bootRun` và đặt `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` và `GREENLIGHT_DEMO_ENABLED=true`.

Tài khoản User là `0346578599`, tài khoản Admin là `0944088601`, mật khẩu ban đầu và OTP demo là `123456`. OTP có hiệu lực 5 phút. Đây là cấu hình demo trên mạng nội bộ.

## Chạy bản dùng chung trên VPS

Cho Spring Boot và PostgreSQL chạy cùng trên VPS Linux đã cài Docker Compose v2.24.4 trở lên. Các điện thoại kết nối cùng địa chỉ HTTPS của API và dùng chung PostgreSQL qua backend. Cấu hình VPS giữ PostgreSQL trong mạng Docker, đặt API tại `127.0.0.1:8080` và khởi động lại dịch vụ cùng Docker. Dùng Tailscale Serve để chia sẻ API cho các thành viên cụ thể.

Từ thư mục gốc của dự án trên VPS, tạo bí mật một lần cho database mới. Giữ lại tệp `backend/.env` cho các lần triển khai sau.

```bash
umask 077
if [ ! -e backend/.env ]; then
  read -r -p 'So dien thoai Admin: ' admin_phone
  printf 'GREENLIGHT_DB_PASSWORD=%s\nGREENLIGHT_ADMIN_PHONE=%s\nGREENLIGHT_ADMIN_PASSWORD=%s\n' \
    "$(openssl rand -hex 24)" "$admin_phone" "$(openssl rand -hex 24)" > backend/.env
fi
docker compose --env-file backend/.env -p greenlight \
  -f backend/compose.yaml -f backend/compose.cloud.yaml up --build -d
curl -fsS http://127.0.0.1:8080/api/health
```

Kiểm tra API trả `database: true`. PostgreSQL lưu dữ liệu trong volume `greenlight-db`. Khi khởi động lần đầu, backend tạo Admin theo số điện thoại và mật khẩu trong `backend/.env`. Giữ bí mật này trên VPS. Bản dùng chung cần database mới và không tự tạo tài khoản mẫu, dự án mẫu hoặc số dư ban đầu.

Sau khi cài và đăng nhập Tailscale trên VPS, chạy `sudo tailscale serve --bg 8080` và chọn **Share** cho máy VPS với từng thành viên cần thử. Trên Android đã bật Tailscale, mở URL HTTPS do Serve in ra kèm `/api/health`. Khi API trả trạng thái thành công, build APK trên máy lập trình và gửi cùng bản APK cho cả nhóm.

```powershell
.\gradlew.bat :app:assembleDebug "-PgreenlightSharedBuild=true" "-PgreenlightBackendUrl=https://<ten-may>.<tailnet>.ts.net/api/"
```

APK nằm tại `app/build/outputs/apk/debug/app-debug.apk`. Admin đăng nhập và vào **Danh mục** để tạo loài cây, dự án và gói. Thành viên tự đăng ký bằng email khi backend đã cấu hình Brevo.

Kiểm tra dữ liệu chung bằng cách đăng nhập cùng một tài khoản trên hai điện thoại. Điểm danh trên máy A và mở lại Ví trên máy B để thấy cùng số dư Seed. Sau đó đổi gói bằng Seed trên máy A và mở danh sách đăng ký bằng tài khoản Admin trên máy B. Chi phí gói mặc định là **100 Seed mỗi cây** trước mức giảm của gói.

Ví VNĐ hỗ trợ **nạp, rút và thanh toán trồng hoặc tặng cây mô phỏng**, bắt đầu từ 0 VNĐ và dùng chung lịch sử trên các máy của cùng một tài khoản. Sau khi duyệt KYC, thử nạp 100.000 VNĐ trên máy A rồi rút 30.000 VNĐ trên máy B. Số dư sau khi tải lại phải là 70.000 VNĐ. Giao dịch ghi vào PostgreSQL. Mục **Đổi quà** riêng sử dụng Seed. Admin đặt đơn giá VNĐ cho loài cây trong **Danh mục → Quản lý giá loài cây**. Loài chưa có giá vẫn xuất hiện trong danh sách đổi bằng Seed.

## OTP email qua Brevo trên Render

Trên web service Render, đặt `GREENLIGHT_DEMO_ENABLED=false`, `GREENLIGHT_SHARED_ENABLED=true` và các biến Admin đã nêu ở trên. Cấu hình `SPRING_DATASOURCE_URL` theo dạng JDBC, `SPRING_DATASOURCE_USERNAME` và `SPRING_DATASOURCE_PASSWORD` để dùng cùng PostgreSQL. Spring Boot lắng nghe cổng `PORT` trên Render. Trong **Environment** của web service thêm:

| Biến | Giá trị |
| --- | --- |
| `BREVO_API_KEY` | API key giao dịch của Brevo |
| `BREVO_SENDER_EMAIL` | `greenlightapp.service@gmail.com` đã xác minh trong Brevo |
| `GREENLIGHT_OTP_SECRET` | Bí mật riêng, tạo bằng `openssl rand -hex 32` |

Khi Brevo giới hạn địa chỉ gọi API, lấy các dải của web service ở **Connect → Outbound** trên Render và thêm vào danh sách IP được phép trong Brevo. API key và bí mật OTP chỉ nằm trên backend.

Kiểm tra trên APK build với `-PgreenlightSharedBuild=true`. Đăng ký với số điện thoại và email, nhập mã từ hộp thư, rồi đăng nhập bằng số điện thoại. Tài khoản cũ chưa có email khôi phục sẽ được dẫn tới màn thêm email khi bắt đầu gửi hồ sơ KYC. Dùng **Quên mật khẩu** để kiểm tra mã đặt lại, đổi mật khẩu và phiên cũ hết hiệu lực. OTP có hạn 5 phút, gửi lại sau 60 giây, tối đa 5 lần thử cho mỗi mã. Với KYC, người dùng gửi hai ảnh giấy tờ và Admin kiểm tra hồ sơ trước khi duyệt.

## Xem dữ liệu bằng pgAdmin 4

Chạy lại Docker Compose với **đúng tên nhóm hiện có** để áp dụng cổng PostgreSQL và giữ volume hiện tại. Ví dụ, với nhóm `greenlight`, chạy `docker --context desktop-linux compose -p greenlight -f backend/compose.yaml up -d`. Nếu Docker Desktop đang hiển thị nhóm `backend`, dùng `-p backend`. Có thể kiểm tra tên nhóm bằng `docker --context desktop-linux compose ls`.

Trong pgAdmin, chọn **Add New Server**, đặt **Name** là `GreenLight Docker`. Trong tab **Connection**, đặt **Host name/address** là `127.0.0.1`, **Port** là `5433`, **Maintenance database** và **Username** đều là `greenlight`. Mật khẩu mặc định của cấu hình demo là `greenlight-demo`. Nếu đã đặt `GREENLIGHT_DB_PASSWORD` khi tạo cơ sở dữ liệu, dùng mật khẩu đó.

Sau khi kết nối, mở **Databases → greenlight → Schemas → public → Tables**. Ví dụ, bấm phải vào bảng `registration`, chọn **View/Edit Data → First 100 Rows** để xem các đơn đã lưu.

## Nối Android

Để nút **Run** trong Android Studio dùng backend trên máy này, tạo `greenlight.local.properties` ở thư mục gốc với dòng `greenlightBackendUrl=http://10.0.2.2:8080/api/`. Giá trị truyền qua `-PgreenlightBackendUrl` được ưu tiên. Sau khi đổi địa chỉ, build và cài lại APK.

Chế độ server được chọn khi build. Với máy ảo Android Studio:

```powershell
.\gradlew.bat :app:assembleDebug "-PgreenlightBackendUrl=http://10.0.2.2:8080/api/"
```

Compose mặc định mở API trên `127.0.0.1`. Điện thoại cắm USB dùng địa chỉ này qua `adb reverse`. Khi demo Wi‑Fi, đặt `GREENLIGHT_BIND_IP` bằng IPv4 của adapter Wi‑Fi trên máy chạy Docker, áp dụng lại Compose với cùng tên nhóm và dùng IP đó khi build APK. PostgreSQL vẫn mở trên loopback của máy chủ. Xem [cách build và cài APK trên điện thoại thật](../README.md#25-demo-trên-điện-thoại-thật).

## Hợp đồng API

Mọi đường dẫn dưới đây có tiền tố `/api`. Gửi `Content-Type: application/json` khi có body và header `token: <access_token>` với API yêu cầu đăng nhập. Login trả `user.account_role` là `user` hoặc `admin`. API mobile trả `error`, `msg`, `code` để tương thích với Android. API Admin dùng mã HTTP 403 khi User gọi chức năng quản trị.

| Luồng | Đường dẫn tiêu biểu | Dữ liệu chính |
|---|---|---|
| Tài khoản | POST `/mobile/account/login`, `/registry`, `/verify_otp`, `/forgotpassword`, `/verify_otp_forgotpassword`, `/changePasswordForgot` trong nhóm `/mobile/account` | `account` là số điện thoại. Dùng `password`, `name` và `otp` tùy thao tác. GET/POST `/mobile/user/kyc` đọc/sửa tên, email, địa chỉ. |
| Khám phá | GET `/mobile/config/projects`, `/mobile/config/project_dettail?id=...`, `/mobile/config/tree`, `/mobile/config/get_package?project_id=...` | Danh mục mở, chi tiết dự án và gói hợp lệ theo từng dự án. Android tìm kiếm trên danh sách tải từ server. |
| Tạo đăng ký | POST `/mobile/transaction/add` | Ví dụ `{"project_id":"lam-dong","tree_id":"lim","package_quantities":{"lam-dong:five":1},"total":475000}`. Server tính lại tổng theo giá loài, số cây và chiết khấu. |
| Thanh toán | POST `/mobile/transaction/confirm_demo_payment?id=...`, GET `/mobile/transaction/check_status_transaction?id=...` | Thanh toán chuyển `UNPAID → PENDING`. Mở ảnh chứng chỉ qua URL trả về và token của chủ đơn. |
| Theo dõi | GET `/mobile/user/history_invest`, `/mobile/transaction/sum2`, `/mobile/config/estimate?tree_id=lim&count=5` | Lịch sử có trạng thái và lý do từ chối. Khu rừng nhận đơn hoàn tất. Ước tính theo mức 8%/năm của bản mô phỏng. |
| Ví | GET `/mobile/user/wallet`, `/mobile/user/history_vn` | Số dư VND và biến động, dùng tiền nguyên đơn vị đồng. |
| Quản lý danh mục | GET `/admin/catalog`, PUT `/admin/projects`, PUT `/admin/packs` | Lưu đối tượng dự án hoặc gói theo ID. Dùng `hidden` để ẩn. Gói có `projectId`, `trees`, `sale`, `max`. |
| Xử lý đăng ký | GET `/admin/registrations`, POST `/admin/registrations/{id}/status` | Danh sách đơn đã thanh toán và tên chủ đơn. Android tìm/lọc danh sách. Gửi `{"status":"APPROVED"}`, `{"status":"REJECTED","reason":"Lý do"}` hoặc `{"status":"COMPLETED"}`. |

`PENDING → APPROVED → COMPLETED` hoặc `PENDING → REJECTED`. Đơn và tài khoản ví được khóa trong giao dịch khi ghi tiền. Ràng buộc duy nhất theo đơn và loại biến động bảo vệ hai nghiệp vụ thanh toán, hoàn tiền. Tên gói, giá và số cây lấy từ bản chụp tại thời điểm tạo đơn. Ẩn hoặc sửa gói chỉ tác động tới đơn tạo sau đó.

## Nhật ký xử lý đơn

Build lại dịch vụ `api` trong đúng nhóm Docker hiện có để Flyway áp dụng migration V5 và tạo bảng `registration_audit`. API `GET /api/admin/registrations/{id}/audit` yêu cầu token Admin và trả `data` theo thứ tự mới nhất trước. Các dòng thanh toán và hoàn tiền trả số tiền cùng `walletEntryId`, trùng với trường `id` trong lịch sử Ví VNĐ.

Dùng hai đơn mới để demo. Duyệt rồi hoàn tất đơn thứ nhất và mở nhật ký để xem hai mốc xử lý. Từ chối đơn thứ hai có lý do, sau đó đối chiếu lý do trong Lịch sử tài trợ cùng số tiền và mã giao dịch trong Ví. Đơn có từ trước migration vẫn hiện trạng thái hiện tại và chỉ có nhật ký cho những thao tác được ghi sau khi cập nhật.

## Demo lợi nhuận trong Khu rừng của tôi

Để bổ sung ngày cho đơn cũ, vào **Admin → Đăng ký → Hoàn tất → Chi tiết đơn → Nhật ký xử lý → Bổ sung ngày hoàn tất**. Chọn ngày trong khoảng từ ngày thanh toán đến hôm nay theo giờ Việt Nam và nhập nguồn xác nhận. Nhật ký hiện ngày hoàn tất thực tế, người bổ sung và thời điểm lưu. User mở lại **Khu rừng của tôi** để xem lợi nhuận và số đơn đã tính. Đơn còn thiếu ngày vẫn được cộng vào số cây.

API dành cho Admin là `POST /api/admin/registrations/{id}/completion-date` với `completedOn` theo định dạng `yyyy-MM-dd` và `source` là nguồn xác nhận. Cần áp dụng migration V7 trước khi dùng tính năng này.

`GET /api/mobile/transaction/sum2` lấy ngày từ nhật ký Hoàn tất theo giờ Việt Nam và tiền đã trừ từ giao dịch thanh toán đã lưu. Phần `data.profit` trả tổng sau khi làm tròn từng đơn cùng số đơn thiếu dữ liệu. Mỗi gói trong `list_history` nhận phần `profit` riêng. API chỉ đọc dữ liệu.

Trong cơ sở dữ liệu demo đã áp dụng V5, đăng ký tài khoản **0800009090** với tên **Demo lợi nhuận khu rừng**, hoàn tất OTP rồi chạy `demo-forest-profit.sql` bằng Query Tool của pgAdmin. Script tạo đúng một đơn 500.000 ₫ hoàn tất trước ngày chạy 90 ngày. Chạy lại script giữ nguyên đơn đã tạo. Trên Android, mở **Khu rừng của tôi** để thấy 9.863 ₫ tại ngày chuẩn bị dữ liệu. Dùng Admin hoàn tất thêm một đơn của tài khoản này để xem 0 ₫ trong ngày đầu.

## API cho luồng 9–11

Khi cập nhật server đang chạy, build lại dịch vụ `api` trong đúng nhóm Docker hiện có. Ví dụ với nhóm `greenlight`:

```powershell
docker --context desktop-linux compose -p greenlight -f backend/compose.yaml up --build -d api
```

Flyway tự áp dụng migration V2 vào PostgreSQL hiện có. Trong pgAdmin, làm mới **Schemas → public → Tables** để thấy `registration_notification`, `favorite_project` và `registration_feedback`.

| Luồng | Method và đường dẫn sau `/api` | Dữ liệu gửi và nhận |
|---|---|---|
| 9 | GET `/mobile/user/notification` | Gửi token của User. Header `index` là số trang bắt đầu từ 0. `data` chứa thông báo mới nhất trước. `index` trả về 0 khi hết trang. |
| 9 | POST `/mobile/user/readNotification` | Gửi `{"id":"<notification-id>"}`. `data` trả thông báo có `isRead=true` và `read_at`. |
| 9, 11 | GET `/mobile/user/registrations/{id}` | Gửi token chủ đơn và mã đơn đầy đủ. `data` trả chi tiết, trạng thái, lý do từ chối nếu có và URL chứng chỉ khi có. |
| 10 | GET `/mobile/user/favorites` | `data` trả danh sách dự án đã lưu còn mở, cùng định dạng với danh sách dự án. |
| 10 | GET, PUT, DELETE `/mobile/user/favorites/{projectId}` | GET đọc trạng thái, PUT lưu, DELETE bỏ lưu. `data.saved` là `true` hoặc `false`. PUT và DELETE có thể gửi lại. |
| 11 | GET, POST `/mobile/user/registrations/{id}/feedback` | Chủ đơn đọc hoặc gửi `{"content":"Cho tôi hỏi lý do đơn bị từ chối?"}`. GET trả mảng trong `data`. POST trả phản hồi vừa tạo trong `data`. |
| 11 | GET `/admin/registrations/{id}/feedback` | Admin đọc danh sách phản hồi của đơn trong `data`. |
| 11 | PUT `/admin/registrations/{id}/feedback/{feedbackId}/reply` | Admin gửi `{"reply":"Dự án đã đủ số cây trong đợt này."}`. Trả lại phản hồi đã cập nhật trong `data`. Nội dung thứ hai khác nội dung đã gửi bị từ chối với HTTP 409. |

Thông báo gồm `id`, `registration_id`, `registration_code`, `status`, `status_label`, `created_at`, `rejection_reason` và `isRead`. Khi User bấm một thông báo, dùng `id` để đánh dấu đã đọc và `registration_id` để tải đúng đơn. Backend ghi thông báo cùng giao dịch đổi trạng thái. Mỗi đơn chỉ có một thông báo cho mỗi trạng thái **Đã duyệt**, **Đã từ chối** hoặc **Hoàn tất**. Các đơn xử lý trước khi cập nhật giữ nguyên lịch sử.

Phản hồi và câu trả lời dài từ 1 đến 2.000 ký tự. `status` có giá trị `WAITING` hoặc `ANSWERED`. `reply` và `replied_at` xuất hiện sau khi có câu trả lời. Phần phản hồi chỉ ghi vào bảng trao đổi của đơn.

## Tài khoản ngân hàng mẫu

Trong Android, mở **Ví của tôi → Tài khoản ngân hàng → Thêm tài khoản**. Tìm `VCB`, chọn Vietcombank rồi nhập tên và số mẫu `0000001234`. Khi mở lại danh sách, số được hiển thị dưới dạng **•••• 1234**. Tài khoản đầu tiên là mặc định. Nếu xóa tài khoản mặc định, hệ thống chọn tài khoản còn lại được thêm sớm nhất.

Flyway áp dụng migration V3 khi dịch vụ API được build và khởi động lại. Cơ sở dữ liệu dùng `bank_catalog` và `user_bank_account`. Các API quản lý yêu cầu header `token` của chủ tài khoản.

| API dưới `/api` | Dữ liệu |
|---|---|
| GET `/config/banks` | Danh mục gồm mã, tên và logo nếu có. |
| GET `/mobile/user/bank` | Danh sách đã che số và cờ `is_default`. |
| POST `/mobile/user/add_bank` | Gửi `bank_code`, `bank_owner` và `bank_account`. |
| POST `/mobile/user/default_bank_account` | Gửi `{"id":"<bank-account-id>"}`. |
| POST `/mobile/user/delete_bank_account` | Gửi `{"id":"<bank-account-id>"}`. |

## Mã giới thiệu

Sau khi build lại API, Flyway áp dụng migration V4. Mỗi tài khoản có một mã riêng. Tài khoản cũ được cấp mã để giới thiệu người mới, còn quan hệ giới thiệu chỉ được tạo khi đăng ký mới xác nhận OTP thành công.

| API dưới `/api` | Dữ liệu |
|---|---|
| GET `/mobile/share/info` | `data.code` là mã của tài khoản đăng nhập. |
| POST `/mobile/account/registry` | Gửi `code_ref` nếu có. API báo lỗi trước khi tạo yêu cầu OTP khi mã sai. |
| GET `/mobile/share/list?index=0` | Danh sách người được chính tài khoản đăng nhập giới thiệu. Mỗi trang tối đa 20 người. `page_count` là chỉ số trang tiếp theo hoặc 0 khi hết. |
| GET `/mobile/share/sum` | `data.count_people` là tổng số tài khoản đã xác nhận OTP được giới thiệu, tính trên mọi trang. |

Để demo, mở **Lan tỏa** bằng tài khoản A và sao chép mã. Đăng ký B bằng mã đó rồi nhập OTP mô phỏng. Đăng nhập lại A để thấy B xuất hiện đúng một lần và bộ đếm tăng một.

Sau khi Admin duyệt KYC mô phỏng, người mới đăng ký qua mã được cộng 50.000 ₫ mô phỏng. Người giới thiệu được cộng 100.000 ₫ mô phỏng sau khi người mới đã được duyệt KYC và thanh toán một đơn tự tài trợ đủ điều kiện. Mỗi loại thưởng chỉ được cộng một lần cho mỗi người mới. Mở một thành viên trong danh sách Lan tỏa để xem trạng thái KYC và thanh toán.

## Kiểm tra

Khi API đã chạy, thử:

```powershell
powershell -ExecutionPolicy Bypass -File backend/smoke.ps1
```

Script tạo một User và dự án kiểm thử, đi qua OTP, phân quyền, hồ sơ, tạo đơn, thanh toán hai lần, duyệt, hoàn tất, chứng chỉ PNG, từ chối hai lần và kiểm tra số dư. Script cũng kiểm tra thông báo đúng chủ đơn, yêu thích đồng bộ giữa hai phiên đăng nhập, User đọc được câu trả lời của Admin, và các thao tác phản hồi giữ nguyên trạng thái đơn cùng số dư. Dự án kiểm thử được ẩn sau khi chạy.

Khi báo cáo, cài hai bản cùng địa chỉ backend. Trên máy thứ nhất, User tạo đơn và thanh toán. Trên máy thứ hai, Admin vào Tổng quan rồi duyệt đơn. Mở lại Lịch sử tài trợ trên máy thứ nhất để xem **Đã duyệt**. Với đơn khác, từ chối và thử lại để kiểm tra lý do và hoàn tiền một lần.
