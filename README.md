# GreenLightAPP

Ứng dụng Android mô phỏng tài trợ trồng cây. Người dùng tìm dự án, chọn loài và gói cây, thanh toán bằng Ví VNĐ mô phỏng, rồi theo dõi đơn và khu rừng. Quản trị viên đăng nhập qua cùng ứng dụng để duyệt KYC, quản lý danh mục, xử lý đơn và trả lời phản hồi.

**Phạm vi đồ án** gồm trồng cây, thanh toán, hoàn tiền, KYC, chứng chỉ, Seed và lợi nhuận mô phỏng. Khi demo, dùng tài khoản và dữ liệu mẫu.

**Bản dùng chung** chạy trên PostgreSQL mới. Admin tự tạo thành viên và danh mục. Thành viên điểm danh, đổi gói cây bằng Seed và có thể nạp/rút VNĐ mô phỏng trong ví. Mọi thiết bị cài bản này dùng chung API HTTPS và dữ liệu máy chủ. Xem [hướng dẫn chạy bản dùng chung](backend/README.md#chạy-bản-dùng-chung-trên-vps).

- [Công nghệ và cấu trúc](#1-công-nghệ-và-cấu-trúc)
- [Cài đặt, triển khai và build APK](#2-cài-đặt-triển-khai-và-build-apk)
- [Tài khoản demo và quyền](#3-tài-khoản-demo-và-quyền)
- [Hướng dẫn sử dụng](#4-hướng-dẫn-sử-dụng)
- [API, dữ liệu và luồng xử lý](#5-api-dữ-liệu-và-luồng-xử-lý)
- [Kiểm thử và xử lý lỗi](#6-kiểm-thử-và-xử-lý-lỗi)
- [Phân công và hồ sơ nộp](#7-phân-công-và-hồ-sơ-nộp)

## 1. Công nghệ và cấu trúc

| Thành phần | Công nghệ | Vai trò trong dự án |
| --- | --- | --- |
| Ứng dụng Android | Java 17 ở mức mã nguồn và bytecode, Android SDK Platform 33, minSdk 28 và targetSdk 33 | Chạy trên Android 9 trở lên. Application ID là `com.example.greenlightapp`. |
| Giao diện | XML, View Binding, AndroidX, Material Components, RecyclerView, MPAndroidChart | Màn User, bảng quản trị Admin, danh sách, biểu đồ lợi nhuận. |
| Kết nối mạng | `HttpURLConnection`, Gson, RxJava 3 và RxLifecycle | Gọi API bằng API Java của Android, gửi token, đọc JSON và quản lý vòng đời yêu cầu mạng. Glide tải ảnh và chứng chỉ PNG. Code Scanner mở camera, ZXing giải mã và tạo mã QR. |
| Build Android | Gradle Wrapper 8.13, Android Gradle Plugin 8.13.2, JDK 21 | Biên dịch module `:app`, chạy kiểm thử và tạo APK. |
| Backend | Java 21, Spring Boot 3.5.16, Spring Web, Spring JDBC, Spring Security Crypto | REST API, phân quyền User/Admin, tính giá và xử lý giao dịch. Mật khẩu được băm. |
| Dữ liệu | PostgreSQL 17, Flyway | Lưu tài khoản, gói cây, đơn, ví, KYC, quà, Seed và các dữ liệu liên quan. Flyway nâng cấp schema khi khởi động API. |
| Triển khai và kiểm tra | Docker Compose, JUnit, Postman, PowerShell, ADB | Chạy API và PostgreSQL, kiểm tra API, build và cài bản thử. pgAdmin dùng để xem cơ sở dữ liệu. |

Mã nguồn Android và backend của dự án viết bằng **Java**. Module Android dùng plugin `com.android.application` và trình biên dịch Java. Tác vụ `verifyJavaSources` chạy trước khi build và phát hiện tệp `.kt` hoặc `.kts` trong `app/src`. Ô nhập, điều hướng, danh sách, định dạng và hộp thoại trước đây dùng NSExtension đã chuyển sang Java và API Android.

Retrofit, OkHttp, Okio và bộ lịch cũ đã được thay bằng API Android và Java. Các màn lịch dùng `CalendarView`. Màn thông báo trong app lấy dữ liệu từ API và dữ liệu mẫu ở chế độ cục bộ.

APK hiện vẫn đóng gói **Kotlin runtime ở tầng thư viện AndroidX**, trong đó có các nhánh Activity, Fragment, Lifecycle và SavedState. Khi đổi thư viện, kiểm tra cả hai cây runtime và DEX để xác định những gì thực sự có trong APK.

```text
GreenLightAPP/
├── app/
│   ├── build.gradle                   # Build Android và địa chỉ backend
│   └── src/main/
│       ├── java/.../greenlight/
│       │   ├── ui/                    # Màn User, Admin và điều hướng
│       │   ├── data/model/            # Dữ liệu gửi và nhận
│       │   ├── data/rest/             # API, Repository và chế độ cục bộ
│       │   └── utils/                 # Tiện ích Android
│       └── res/                       # Layout XML, ảnh, màu, chuỗi
├── backend/
│   ├── build.gradle                   # Gradle build riêng của Spring Boot
│   ├── src/main/java/vn/greenlight/backend/
│   ├── src/main/resources/db/migration/
│   ├── compose.yaml                    # Hai dịch vụ api và db
│   ├── GreenLight.postman_collection.json
│   └── smoke.ps1
└── GreenLight-Bao-cao-Android.pptx
```

### Hai chế độ chạy

| Chế độ | Cấu hình lúc build Android | Dữ liệu và cách dùng |
| --- | --- | --- |
| **Server** | Có `greenlightBackendUrl` | Android gọi Spring Boot. PostgreSQL lưu dữ liệu chung cho nhiều thiết bị. Dùng để demo đầy đủ chức năng. |
| **Cục bộ** | `greenlightBackendUrl` rỗng | `MockApi` và `DemoStore` dùng dữ liệu mẫu trên thiết bị. Phù hợp xem giao diện và thử các nghiệp vụ mock hiện có. Seed và thao tác nạp/rút ví cần server. |

Đổi chế độ cần **build lại, cài lại APK và đăng nhập lại**. Mỗi chế độ dùng kho dữ liệu riêng.

## 2. Cài đặt, triển khai và build APK

### 2.1 Chuẩn bị

- Cài Android Studio, Android SDK Platform 33 và Android SDK Platform-Tools. Chuẩn bị máy ảo hoặc điện thoại Android 9 trở lên.
- Chọn **JDK 21** cho Gradle trong **Settings → Build, Execution, Deployment → Build Tools → Gradle**. Khi build từ terminal, dùng JDK 21 cho `JAVA_HOME`.
- Để chạy server theo cách bên dưới, cài và mở Docker Desktop ở chế độ Linux containers. Lần đầu cần mạng để lấy image và thư viện.
- Mở thư mục gốc có [settings.gradle](settings.gradle) trong Android Studio. `local.properties` do Android Studio tạo theo SDK trên máy.

### 2.2 Chạy backend và PostgreSQL bằng Docker

Mở PowerShell trong thư mục gốc dự án.

```powershell
docker compose -f .\backend\compose.yaml up --build -d
docker compose -f .\backend\compose.yaml ps
Invoke-RestMethod http://localhost:8080/api/health
```

API dùng cổng **8080** mặc định. Kết quả health thành công có `database: true` và `error: false`. PostgreSQL dùng cổng **5433** trên máy chủ và cổng **5432** trong mạng Docker. Docker Compose bật tài khoản và OTP mẫu. Flyway tự áp dụng các migration đang có trong backend.

Compose mặc định mở API tại `127.0.0.1`. Mục 2.5 hướng dẫn kết nối điện thoại thật qua USB hoặc mở API trên địa chỉ Wi‑Fi nội bộ khi cần demo nhiều máy.

```powershell
# Xem log API
docker compose -f .\backend\compose.yaml logs --tail 100 api

# Build lại API sau khi sửa mã backend
docker compose -f .\backend\compose.yaml up --build -d api

# Dừng dịch vụ, dữ liệu PostgreSQL vẫn nằm trong volume
docker compose -f .\backend\compose.yaml down
```

Dùng cùng tên nhóm Compose cho các lần chạy. Nếu dự án hiện tại được khởi tạo bằng `-p greenlight` hoặc một tên khác, thêm đúng `-p <tên-nhóm>` vào các lệnh tương ứng. Tùy chọn `down -v` xóa volume cơ sở dữ liệu. Khi cổng 8080 bận, đặt `$env:GREENLIGHT_PORT = '8081'` trước khi chạy Compose rồi cập nhật URL API và URL Android sang cổng 8081.

**Chạy backend ngoài Docker** khi đã chuẩn bị PostgreSQL, database và tài khoản kết nối. Ví dụ chạy API bằng JDK 21 và Gradle Wrapper của repo.

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://localhost:5432/greenlight'
$env:SPRING_DATASOURCE_USERNAME = 'greenlight'
$env:SPRING_DATASOURCE_PASSWORD = '<mat-khau-postgresql>'
$env:GREENLIGHT_DEMO_ENABLED = 'true'
.\gradlew.bat -p backend bootRun
```

Có thể tạo JAR bằng `.\gradlew.bat -p backend bootJar` và chạy `java -jar .\backend\build\libs\greenlight-backend-1.0.0.jar` với cùng biến môi trường. Nếu PostgreSQL lấy từ Compose nhưng API chạy trên máy chủ, dùng cổng **5433** trong URL JDBC.

### 2.3 Nối Android với backend

Tạo hoặc sửa `greenlight.local.properties` tại gốc dự án. Địa chỉ cần kết thúc bằng `/api/`.

| Thiết bị | Ví dụ giá trị `greenlightBackendUrl` |
| --- | --- |
| Android Emulator của Android Studio | `http://10.0.2.2:8080/api/` |
| Điện thoại thật qua Wi‑Fi | `http://192.168.1.25:8080/api/`, xem mục 2.5 |
| Điện thoại thật qua USB | `http://127.0.0.1:8080/api/`, dùng `adb reverse` theo mục 2.5 |
| Chạy cục bộ | Đặt giá trị rỗng hoặc bỏ thuộc tính |

Bản debug thông thường chấp nhận HTTP hoặc HTTPS, URL rỗng bật chế độ cục bộ. Bản release và bản debug với `-PgreenlightSharedBuild=true` yêu cầu URL HTTPS của máy chủ dùng chung.

Ví dụ file khi dùng máy ảo.

```properties
greenlightBackendUrl=http://10.0.2.2:8080/api/
```

Thuộc tính `-PgreenlightBackendUrl` trong lệnh build được ưu tiên hơn file cục bộ.

### 2.4 Build và cài ứng dụng

Trong Android Studio, đồng bộ Gradle, chọn cấu hình **app**, chọn thiết bị rồi bấm **Run**. Hoặc chạy từ PowerShell.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
# Ví dụ build cho điện thoại thật, thay IP theo máy chạy backend
.\gradlew.bat :app:assembleDebug "-PgreenlightBackendUrl=http://192.168.1.25:8080/api/"
# Build bản release kết nối server, thay tên miền bằng địa chỉ thật
.\gradlew.bat :app:assembleRelease "-PgreenlightBackendUrl=https://api.example.com/api/"
# Build bản debug để thử dữ liệu cục bộ
.\gradlew.bat :app:assembleDebug "-PgreenlightBackendUrl="
```

APK debug nằm ở `app/build/outputs/apk/debug/app-debug.apk`. Có thể mở APK trên điện thoại để cài hoặc cài qua ADB sau khi bật **USB debugging**.

```powershell
adb devices -l
adb -d install -r .\app\build\outputs\apk\debug\app-debug.apk
```

Dùng `adb -d` khi kết nối đúng một điện thoại thật. Với nhiều thiết bị, dùng `adb -s <serial> install -r ...`. Hai bản APK dùng địa chỉ backend khác nhau cần được build và lưu riêng nếu muốn cài cho cả emulator và điện thoại thật.

### 2.5 Demo trên điện thoại thật

**USB** dùng được khi Wi‑Fi lớp học chặn kết nối giữa các thiết bị. Để Docker chạy với địa chỉ mặc định `127.0.0.1`. Cắm điện thoại Android 9 trở lên bằng cáp có truyền dữ liệu, bật **USB debugging** và chấp nhận yêu cầu trên điện thoại. Chạy từ thư mục gốc của dự án.

```powershell
.\tools\build-phone-demo.ps1
adb -d reverse tcp:8080 tcp:8080
adb -d install -r .\build\phone-demo\GreenLight-USB.apk
```

Giữ cáp khi demo và chạy lại `adb reverse` nếu kết nối lại. Khi đổi cổng API, truyền `-Port` cho script và đổi cả hai cổng trong lệnh `adb reverse`.

**Wi‑Fi** phù hợp để chạy hai điện thoại cùng lúc. Dùng `ipconfig` để lấy IPv4 của adapter Wi‑Fi, thay IP ví dụ và dùng đúng tên nhóm Docker hiện có.

```powershell
$env:GREENLIGHT_BIND_IP = '192.168.1.25'
docker compose -p greenlight -f .\backend\compose.yaml up --build -d api
.\tools\build-phone-demo.ps1 -LanIp $env:GREENLIGHT_BIND_IP
```

Trên điện thoại cùng Wi‑Fi, mở `http://192.168.1.25:8080/api/health` với IP đã chọn. Nếu thấy `database: true`, chép và cài `build/phone-demo/GreenLight-WiFi.apk` trên điện thoại. Nếu chỉ máy tính mở được địa chỉ đó, kiểm tra tường lửa và việc Wi‑Fi có cho các thiết bị kết nối với nhau hay không. Demo dùng tài khoản mẫu và dữ liệu mẫu.

Sau buổi demo Wi‑Fi, đưa API về địa chỉ mặc định bằng cách xóa biến `GREENLIGHT_BIND_IP` trong PowerShell và chạy lại Compose cho dịch vụ `api` với cùng tên nhóm. Kết quả trên điện thoại thật có thể ghi lại bằng một lượt User đăng nhập, gửi đơn và Admin thấy đơn trên cùng backend.

## 3. Tài khoản demo và quyền

| Vai trò | Số điện thoại mẫu | Mật khẩu ban đầu | Sau khi đăng nhập |
| --- | --- | --- | --- |
| User | `0346578599` | `123456` | Trang chủ User |
| Admin | `0944088601` | `123456` | Quản trị Greenlight |

OTP demo là `123456`, có hiệu lực **5 phút** ở chế độ server. Mật khẩu và số dư hiện tại phản ánh dữ liệu đã lưu. Mức khởi tạo Ví VNĐ mẫu là **10.000.000 ₫** mỗi tài khoản mới. Tài khoản User mới cần được duyệt **KYC** trước khi sử dụng các thao tác được bảo vệ như đăng ký trồng cây, thanh toán, tặng cây, nạp/rút ví, liên kết ngân hàng hoặc đổi quà Seed.

User đăng xuất qua **Cá nhân → Đăng xuất**. Admin dùng **Tài khoản → Đăng xuất**. Sau khi xác nhận, app đưa về đăng nhập. Màn giới thiệu dành cho lần dùng đầu.

## 4. Hướng dẫn sử dụng

### 4.1 Mười một luồng chính

| # | Luồng | Thao tác và kết quả cần thấy |
| --- | --- | --- |
| 1 | **Tài khoản, OTP và phân quyền** | Từ Đăng nhập, chọn **Đăng ký**, điền thông tin và xác nhận OTP. Có thể nhập hoặc quét mã giới thiệu. **Quên mật khẩu** dùng OTP trước khi đặt mật khẩu mới. Mở **Cá nhân → Thông tin tài khoản** để sửa hồ sơ, hoặc **Đổi mật khẩu** để đặt mật khẩu khác. Đăng nhập hai vai trò để đối chiếu điều hướng và quyền. |
| 2 | **Khám phá dự án** | Mở **Trang chủ → Khu vực**. Thử tìm `lam dong` hoặc `Lâm Đồng`, mở chi tiết để xem thông tin dự án và chọn đăng ký. Có thể đi từ tab **Trồng cây** qua một gói tài trợ. |
| 3 | **Đăng ký trồng cây** | Chọn dự án, loài cây, gói và số lượng. Kiểm tra tổng số cây, giảm giá và số tiền trước khi xác nhận. Ví dụ, hai gói 5 cây Lim xanh giá 100.000 ₫/cây, giảm 5%, cho tổng 10 cây và 950.000 ₫ nếu danh mục mẫu còn nguyên. Server kiểm tra dự án, gói và giá tại lúc tạo đơn. |
| 4 | **Thanh toán mô phỏng và chứng chỉ** | Bấm **Xác nhận thanh toán mô phỏng**. Nếu thành công, Ví trừ tiền một lần và đơn chuyển sang **Chờ duyệt**. Dùng nút về Trang chủ hoặc xem đơn ở màn kết quả. Mở **Cá nhân → Chứng chỉ** để xem ảnh PNG ngay trong danh sách hoặc bấm **Xem chứng chỉ**. Chứng chỉ mẫu khả dụng sau thanh toán khi đơn còn hiệu lực. |
| 5 | **Lịch sử, khu rừng và lợi nhuận** | Mở **Cá nhân → Lịch sử tài trợ** để xem trạng thái, chi tiết và lý do từ chối. Bấm **Xem chi tiết** trên thẻ khu rừng ở Cá nhân để mở **Khu rừng của tôi**. App gộp theo mã dự án. Chạm từng cụm để xem tổng cây, số cây tự tài trợ, quà đã nhận, cây đổi Seed và các đơn liên quan. **Trang chủ → Lợi nhuận** dùng để thử phương án theo loài và số cây. |
| 6 | **Ví VNĐ và Seed** | Mở tab **Ví của tôi** để xem hai số dư riêng và hai lịch sử. Trong lịch sử VNĐ, chọn bộ lọc có sẵn và đối chiếu biến động thanh toán, hoàn tiền, nạp/rút hoặc thưởng giới thiệu. Giao dịch gắn với đơn có thể mở chi tiết theo mã do API trả về. |
| 7 | **Admin quản lý danh mục** | Mở tab **Danh mục** để thêm, sửa, ẩn hoặc hiện dự án. Mỗi dự án có địa điểm, trạng thái và số gói. Vào **Quản lý gói cây** để chỉnh số cây, phần trăm giảm và giới hạn số gói. Mở bảng giá theo loài hoặc chỉnh thử chiết khấu để xem trước giá. Gói ẩn biến mất khỏi lựa chọn mới. Đơn đã tạo vẫn giữ dữ liệu giá lúc tạo. |
| 8 | **Admin xử lý đăng ký** | **Tổng quan** hiện số đơn chờ duyệt, đã duyệt, hoàn tất và các yêu cầu gần đây. Chạm chỉ số để mở danh sách lọc. Tab **Đăng ký** hỗ trợ tìm theo mã hoặc tên. Duyệt hoặc từ chối đơn chờ duyệt. Khi từ chối cần nhập lý do. Đơn đã duyệt có thể đánh dấu **Hoàn tất**. Xem **Nhật ký xử lý** để đối chiếu người xử lý, thời điểm, lý do và mã giao dịch. |
| 9 | **Thông báo trạng thái** | Sau khi Admin đổi trạng thái, User mở **chuông ở Trang chủ**. Bấm thông báo để đánh dấu đã đọc và mở đúng đơn. Thông báo hiển thị mã đơn, mốc thời gian và trạng thái. User đọc lý do từ chối trong chi tiết đơn. |
| 10 | **Dự án yêu thích** | Trong chi tiết, bấm **Lưu dự án**. Vào **Khu vực → Dự án đã lưu** để xem danh sách hoặc **Bỏ lưu** ngay trên thẻ. Dự án đã ẩn hiện **Tạm ngừng đăng ký** ở cả danh sách và chi tiết. User vẫn xem được chi tiết và lịch sử đơn cũ. Ở chế độ server, kiểm tra đồng bộ bằng cùng tài khoản trên thiết bị thứ hai. |
| 11 | **Phản hồi về đơn** | User mở chi tiết đơn, nhập phản hồi và xem trạng thái **Chờ trả lời**. Admin mở chi tiết đăng ký tương ứng và gửi câu trả lời. User mở lại đơn để đọc trạng thái **Đã trả lời**. Mỗi phản hồi có một câu trả lời. Thao tác giữ nguyên số dư và trạng thái đơn. |

### 4.2 Chức năng bổ sung

| Chức năng | Cách dùng và quy tắc |
| --- | --- |
| **KYC mô phỏng** | User vào **Cá nhân → Xác minh tài khoản**. Có thể điền thông tin KYC hoặc chọn **Gửi yêu cầu mô phỏng** để demo không cần ảnh giấy tờ. Admin mở tab **KYC**, chọn yêu cầu và bấm **Duyệt KYC**. User mở lại màn xác minh hoặc bấm **Cập nhật trạng thái** để kiểm tra. |
| **Nạp Ví VNĐ** | Vào **Ví của tôi → Nạp tiền**. Bảng hiện thông tin demo MB Bank, số tài khoản 2111022006, tên GreenLight. Nhập số tiền và bấm **Nạp mô phỏng**. Số dư và lịch sử cập nhật sau khi thành công. Bản đồ án xử lý toàn bộ giao dịch trong ví ảo. |
| **Liên kết và rút về ngân hàng mẫu** | Vào **Ví của tôi → Tài khoản ngân hàng → Thêm tài khoản**. Ví dụ chọn VCB rồi dùng số mẫu `0000001234`, được hiển thị dưới dạng che số. Kiểm tra các thao tác đặt mặc định và xóa. Khi rút, chọn tài khoản đã lưu, nhập số tiền và xác nhận. Giao dịch rút thay đổi số dư mô phỏng khi hợp lệ. |
| **Tặng và nhận cây** | Từ **Trang chủ → Tặng cây**, chọn dịp, nhập thông tin người nhận, chọn dự án, loài, gói và thanh toán. Khi đơn được duyệt hoặc hoàn tất và tới giờ gửi nếu có, người nhận mở **Cá nhân → Quà của tôi → Chưa mở → Mở quà**. Quà đã mở nằm ở tab **Đã nhận**. User có thể xem chi tiết, chứng chỉ và số cây trong khu rừng. |
| **Mã và thưởng giới thiệu** | Từ Trang chủ mở mục **Lan tỏa**, sao chép mã hoặc dùng QR. Người mới nhập mã khi đăng ký và hoàn tất OTP để ghi nhận người giới thiệu. Người mới nhận 50.000 ₫ mô phỏng khi được duyệt KYC. Người giới thiệu nhận 100.000 ₫ khi người mới đã duyệt KYC và thanh toán đơn tự tài trợ đủ điều kiện. Mỗi khoản thưởng ghi một lần. Chạm một người trong danh sách Lan tỏa để xem hai mốc và trạng thái thưởng. |
| **Điểm danh Seed** | Mở **Trang chủ → Điểm danh** và bấm **Điểm danh hôm nay** để nhận Seed. Server ghi nhận tối đa một lượt mỗi ngày theo giờ Việt Nam. Ngày 1–6 được 100 Seed, ngày 7 ngẫu nhiên 100–1.000 Seed. Bỏ một ngày thì chu kỳ bắt đầu lại. |
| **Đổi quà Seed** | Mở **Trang chủ → Đổi quà**. Chọn gói, đánh dấu loài và bấm **Xác nhận loài cây**. Cần KYC và đủ Seed để xác nhận đổi. Mức quy đổi là 100 Seed cho 10.000 ₫ giá trị sau giảm. Đơn đổi quà chờ Admin duyệt. Khi Admin từ chối, Seed được hoàn lại một lần. |
| **Hợp đồng mẫu** | Mở **Trang chủ → Hợp đồng** hoặc **Cá nhân → Hợp đồng của bạn** để xem danh sách và trạng thái ký trong luồng mô phỏng. |
| **Tin tức, hướng dẫn và hỗ trợ** | Trang chủ có banner, Tin tức và Câu hỏi thường gặp. Vào **Cá nhân** để mở **Liên hệ**, **Chính sách và điều khoản** hoặc hộp **Hỗ trợ** với Hotline và Fanpage. |

### 4.3 Ba cách xem lợi nhuận mô phỏng

| Màn hình | Đầu vào | Cách tính và hiển thị |
| --- | --- | --- |
| **Trang chủ → Lợi nhuận** | Loài cây và số cây | Dùng đơn giá loài trước giảm nhân số cây. Lãi đơn 8%/năm. Biểu đồ và bảng hiển thị lợi nhuận lũy kế theo năm, tối đa 5 năm. |
| **Trồng cây → Tích lũy** | Dự án, loài, số gói và kỳ hạn | Tính trên tiền tài trợ sau giảm với lãi đơn 8%/năm. Chọn 1, 3, 6 tháng hoặc 1, 2, 3, 5 năm. Công thức là tiền tài trợ × 8% × số tháng ÷ 12, làm tròn tới đồng. Hiện lợi nhuận và tổng gốc cộng lợi nhuận. Kỳ hạn dùng để so sánh ước tính, không tạo lịch trả lãi vào Ví. |
| **Cá nhân → Khu rừng của tôi** | Đơn tự tài trợ đã hoàn tất và tiền đã thanh toán | Lấy ngày hoàn tất theo giờ Việt Nam. Ngày hoàn tất là ngày 0. Công thức là tiền đã thanh toán × 8% × số ngày ÷ 365, giới hạn 1.825 ngày. Làm tròn từng đơn rồi cộng. Quà đã nhận và đơn đổi Seed góp số cây, không góp lợi nhuận của người nhận. |

Ví dụ Tích lũy với tiền tài trợ sau giảm **100.000 ₫**, lợi nhuận sau **1 tháng** là **667 ₫**, sau **1 năm** là **8.000 ₫** và sau **5 năm** là **40.000 ₫**.

Đơn cũ thiếu ngày hoàn tất vẫn góp số cây. Nếu có ngày đáng tin cậy, Admin mở **Đăng ký → Chi tiết → Nhật ký xử lý → Bổ sung ngày hoàn tất**, chọn ngày từ ngày thanh toán đến hôm nay và nhập nguồn. App sẽ tính lại khi User mở khu rừng. Để chuẩn bị bộ dữ liệu minh họa 90 ngày, xem [hướng dẫn backend và script mẫu](backend/README.md).

## 5. API, dữ liệu và luồng xử lý

### 5.1 Từ thao tác Android đến PostgreSQL

```text
Màn Android (Java + XML)
  → Repository / JavaHttpService
  → Controller Spring Boot
  → kiểm tra token, vai trò và quy tắc nghiệp vụ
  → Spring JDBC / PostgreSQL
  → trả JSON hoặc ảnh PNG về Android
```

Lịch sử trạng thái của đơn VNĐ thông thường:

```text
UNPAID (Chờ thanh toán)
  → PENDING (Chờ duyệt)
      → APPROVED (Đã duyệt) → COMPLETED (Hoàn tất)
      → REJECTED (Đã từ chối) → hoàn tiền mô phỏng
```

Đổi Seed vào hàng chờ duyệt sau khi trừ điểm, với khoản hoàn Seed khi từ chối. Nhật ký ghi các thao tác xử lý và ID bút toán liên quan. Khi User thử lại thanh toán hoặc Admin thử lại thao tác từ chối, ràng buộc giao dịch bảo vệ số dư khỏi bị trừ hoặc hoàn lặp.

### 5.2 Các API tiêu biểu

Các đường dẫn bên dưới tính từ `/api`. Với API cần xác thực, gửi header `token: <access_token>`. Với body JSON, gửi `Content-Type: application/json`. API mobile thường trả `error`, `msg` và `code` ngoài dữ liệu. Dùng tài khoản Admin để gọi các đường dẫn `/admin`.

| Nhóm | Đường dẫn tiêu biểu |
| --- | --- |
| Kiểm tra server | GET `/health` |
| Tài khoản và KYC | POST `/mobile/account/login`, `/mobile/account/registry`, `/mobile/account/verify_otp`; GET `/mobile/user/kyc`; POST `/mobile/user/kyc/request` |
| Dự án, loài và gói | GET `/mobile/config/projects`, `/mobile/config/project_dettail`, `/mobile/config/tree`, `/mobile/config/get_package` |
| Đăng ký, thanh toán và chứng chỉ | POST `/mobile/transaction/add`, `/mobile/transaction/confirm_demo_payment`; GET `/mobile/user/certification`, `/mobile/certificates/{id}` |
| Lịch sử, khu rừng và lợi nhuận | GET `/mobile/user/history_invest`, `/mobile/transaction/sum2`, `/mobile/config/estimate` |
| Ví và ngân hàng | GET `/mobile/user/wallet`, `/mobile/user/history_vn`, `/config/banks`, `/mobile/user/bank`; POST `/mobile/user/deposit_demo`, `/mobile/withdraw/add` |
| Thông báo, yêu thích và phản hồi | GET `/mobile/user/notification`, `/mobile/user/favorites`, `/mobile/user/registrations/{id}/feedback`; POST `/mobile/user/readNotification`, `/mobile/user/registrations/{id}/feedback`; PUT/DELETE `/mobile/user/favorites/{projectId}` |
| Quà, giới thiệu và Seed | GET `/mobile/user/gifts`, `/mobile/share/info`, `/mobile/share/list`, `/mobile/seed`, `/mobile/seed/offers`; POST `/mobile/transaction/update_gift`, `/mobile/seed/check-in`, `/mobile/seed/redeem` |
| Admin | GET `/admin/catalog`, `/admin/registrations`, `/admin/registrations/{id}/audit`, `/admin/kyc`; PUT `/admin/projects`, `/admin/packs`, `/admin/registrations/{id}/feedback/{feedbackId}/reply`; POST `/admin/registrations/{id}/status`, `/admin/registrations/{id}/completion-date`, `/admin/kyc/{phone}/approve` |

Payload, tên trường và ví dụ gọi API nằm trong [README backend](backend/README.md) và [bộ request Postman](backend/GreenLight.postman_collection.json).

### 5.3 Xem dữ liệu bằng pgAdmin

Trong pgAdmin, chọn **Register → Server**. Dùng host `127.0.0.1`, port `5433`, database và username `greenlight`. Với Compose mặc định, mật khẩu demo là `greenlight-demo`. Nếu đã cấu hình `GREENLIGHT_DB_PASSWORD` lúc tạo DB thì dùng mật khẩu tương ứng.

Mở **Databases → greenlight → Schemas → public → Tables**, hoặc dùng **Query Tool** với truy vấn chỉ đọc.

```sql
SELECT id, project, count, total, status, created_at
FROM public.registration
ORDER BY created_at DESC
LIMIT 20;
```

| Nhóm bảng | Ví dụ |
| --- | --- |
| Tài khoản | `account`, `session_token`, `otp_challenge` |
| Danh mục và đơn | `project`, `tree_species`, `tree_pack`, `registration`, `registration_pack` |
| Ví, ngân hàng và Seed | `wallet_entry`, `bank_catalog`, `user_bank_account`, `seed_entry` |
| Theo dõi và tương tác | `registration_audit`, `registration_notification`, `registration_feedback`, `favorite_project`, `registration_gift` |

Lịch sử thay đổi schema nằm trong [các migration Flyway](backend/src/main/resources/db/migration).

## 6. Kiểm thử và xử lý lỗi

### 6.1 Kiểm thử Android và API

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
powershell -ExecutionPolicy Bypass -File .\backend\smoke.ps1 -BaseUrl http://localhost:8080/api
```

- Kiểm thử Android chạy các bài JUnit trong [app/src/test](app/src/test). Kết quả HTML nằm tại `app/build/reports/tests/testDebugUnitTest/index.html`.
- Script API chạy trên server demo và tạo dữ liệu kiểm thử. Dùng DB demo riêng nếu muốn bảo toàn dữ liệu chuẩn bị cho buổi báo cáo.
- Trong Postman, dùng **Import** để nhập [GreenLight.postman_collection.json](backend/GreenLight.postman_collection.json). Đặt `baseUrl` theo môi trường, chạy health, rồi đăng nhập User và Admin trước các request sử dụng token của vai trò đó. Request đối chiếu phân quyền dùng token User gọi API Admin phải trả **403**. Bộ request có bước ghi DB và thay đổi số dư demo.

Kiểm tra ngôn ngữ mã nguồn và các phụ thuộc đi vào APK.

```powershell
.\gradlew.bat :app:verifyJavaSources
.\gradlew.bat :app:dependencyInsight --configuration debugRuntimeClasspath --dependency kotlin-stdlib
.\gradlew.bat :app:dependencyInsight --configuration releaseRuntimeClasspath --dependency kotlin-stdlib
```

Kiểm tra trực tiếp các lớp và tham chiếu trong DEX bằng JDK 21.

```powershell
java .\tools\VerifyJavaApk.java .\app\build\outputs\apk\debug\app-debug.apk
java .\tools\VerifyJavaApk.java .\app\build\outputs\apk\release\app-release-unsigned.apk
```

Công cụ trả mã thoát `1` nếu còn dấu vết runtime Kotlin trong DEX hoặc metadata đóng gói. Với APK đã qua R8, truyền thêm tệp `mapping.txt` tương ứng làm đối số thứ hai để kiểm tra cả tên lớp gốc. APK hiện tại vẫn có Kotlin runtime từ AndroidX, nên bước kiểm tra này báo chưa đạt.

Trong bản thử nghiệm dùng R8, DEX đã đổi tên các lớp Kotlin. Đối chiếu với `mapping.txt` vẫn xác định được 53 lớp Kotlin trong APK. Đây là kết quả kiểm tra thu gọn, APK debug và release thông thường vẫn dùng cấu hình build ở mục 2.

Sau khi đổi lớp kết nối mạng và lịch, debug build thành công và 11 bài JUnit đạt. Hai bài kiểm thử HTTP xác minh mã hóa đường dẫn và tham số, gửi token và JSON, đọc kiểu phản hồi và báo thông báo lỗi của máy chủ. Trên máy ảo ở chế độ cục bộ, app hiển thị lịch sử ví và lọc theo khoảng ngày đã chọn.

Bản release báo lỗi với URL HTTP. APK release chưa ký đã được tạo để kiểm tra DEX, với tác vụ lint được bỏ qua do môi trường kiểm tra thiếu thư viện lint. Kiểm thử đầy đủ 11 luồng với PostgreSQL trên điện thoại thật vẫn cần thực hiện theo kịch bản bên dưới.

### 6.2 Kịch bản trình bày trên hai thiết bị

1. Khởi động API, kiểm tra health và cài APK trỏ cùng server. Đăng nhập User trên thiết bị A, Admin trên B. Nếu dùng tài khoản mới, thử OTP rồi duyệt KYC ở tab riêng.
2. User tìm Lâm Đồng, chọn gói cây, ghi lại số dư và thanh toán mô phỏng. Kiểm tra tiền bị trừ một lần, đơn chờ duyệt và ảnh chứng chỉ trong danh sách.
3. Admin mở đơn từ Tổng quan, duyệt rồi đánh dấu hoàn tất. User mở thông báo và khu rừng, bấm cụm dự án để xem gói. Đơn vừa hoàn tất trong ngày có lợi nhuận lũy kế bằng 0 ₫.
4. Tạo đơn thứ hai và từ chối có lý do. Kiểm tra giao dịch hoàn tiền và nhật ký bằng cùng mã đơn. User gửi phản hồi, Admin trả lời, User mở lại để đọc.
5. Lưu dự án và kiểm tra đồng bộ. Demo thêm một nhánh tùy thời lượng như gửi quà giữa hai User, đổi Seed hoặc mở Lan tỏa để xem tiến độ thưởng. Đổi thử kỳ hạn Tích lũy để đối chiếu số tiền ước tính.

Kiểm tra thêm trường hợp Admin ẩn dự án đang được User lưu. User mở **Dự án đã lưu**, đối chiếu nhãn **Tạm ngừng đăng ký** trên thẻ và chi tiết rồi bấm **Bỏ lưu** ngay ở danh sách. Với khu rừng, kiểm tra hai đơn cùng mã dự án được gộp đúng và một đơn tự tài trợ hoàn tất trong ngày hiện **0 ₫**. Sau khi đổi thư viện, mở lại camera quét QR, ảnh dự án, ảnh chứng chỉ, nhập số tiền, kiểm tra nút quay lại và thử khởi động bản cục bộ.

Trước khi nộp, kiểm tra APK trên điện thoại thật, ghi lại phiên bản Android, quay lại các bước chính và ghi rõ kịch bản nào đã chạy đạt.

### 6.3 Lỗi thường gặp

| Hiện tượng | Cách kiểm tra và xử lý |
| --- | --- |
| Gradle báo JVM không tương thích | Chọn Gradle JDK 21 trong Android Studio. Chạy `java -version` và `.\gradlew.bat -version` để đối chiếu terminal. |
| Không build được lần đầu | Cài Android SDK Platform 33, kiểm tra `local.properties`, kết nối Maven và quá trình tải Gradle, rồi đồng bộ lại. |
| ADB báo `offline` hoặc emulator đang chạy nhưng không kết nối | Kiểm tra `adb devices -l`. Trong Device Manager, dừng AVD bị treo rồi dùng **Cold Boot Now**. Với điện thoại thật, mở khóa màn hình và kiểm tra USB debugging. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | APK và app cũ có cùng Application ID nhưng khác chữ ký. Cài với cùng keystore nếu cần giữ dữ liệu. Gỡ app cũ sẽ xóa dữ liệu app trên thiết bị. |
| API không mở được từ app | Kiểm tra health trên máy chủ và từ điện thoại, đúng IP/cổng, URL kết thúc bằng `/api/` và APK đã build theo cấu hình mới. |
| User không thấy nạp/rút, đổi Seed hoặc bị yêu cầu xác minh | Kiểm tra đang chạy chế độ server, mở trạng thái KYC và dùng Admin duyệt nếu đang chờ. |
| API trả 401/403 hoặc OTP sai | Đăng nhập lại và dùng token đúng vai trò. Với OTP demo, kiểm tra server đã bật demo, mã và thời gian hiệu lực. |
| Dữ liệu khác giữa hai máy | Kiểm tra cả hai APK trỏ về cùng backend, cùng chế độ và đúng tài khoản. Chế độ cục bộ dùng dữ liệu từng thiết bị. |

## 7. Phân công và hồ sơ nộp

### 7.1 Phân công 11 luồng

| Thành viên        | Luồng | Phần trình bày |
|-------------------| --- | --- |
| Đào Gia Huy       | 1, 11 | OTP, phân quyền, gửi và trả lời phản hồi. |
| Bùi Mạnh Hiếu     | 2, 10 | Tìm dự án có dấu/không dấu, xem chi tiết và lưu yêu thích. |
| Nguyễn Văn Duy    | 3, 4 | Chọn loài và gói, đối chiếu giá, thanh toán mô phỏng và xem chứng chỉ. |
| Nguyễn Lê Gia Bảo | 5, 6 | Mở Khu rừng của tôi, xem lịch sử tài trợ và cách tính lợi nhuận mô phỏng. Đối chiếu khoản thanh toán và hoàn tiền trong Ví theo mã đơn. |
| Hà Trọng Việt Anh | 7, 8, 9 | Quản lý dự án và gói cây. Duyệt, từ chối hoặc hoàn tất đơn và kiểm tra nhật ký xử lý. Chuyển sang User để mở thông báo và kiểm tra app dẫn đến đúng đơn. |

Android dùng một Gradle module `:app`. Các thành viên phụ trách màn hình và nhóm nghiệp vụ tương ứng. Khi viết báo cáo, ghi thêm tên file, API và thao tác demo thực tế của từng người.

### 7.2 Đối chiếu tiêu chí chấm điểm

| Tiêu chí | Tỷ trọng | Minh chứng |
| --- | --- | --- |
| Thiết kế giao diện | 10% | Nộp tài liệu Figma, Canva hoặc bản xuất theo yêu cầu của giảng viên, có màn hình chính cho User/Admin. |
| Phân tích thiết kế chức năng | 10% | Đối chiếu mẫu giảng viên. Nêu tác nhân, quyền, luồng chính, ngoại lệ và kết quả mong đợi. |
| Xây dựng giao diện | 30% | Dùng bản APK thực tế để đối chiếu với tài liệu thiết kế. |
| Xây dựng chức năng | 40% | Chạy demo các luồng, ghi kết quả kiểm tra và phần mỗi thành viên phụ trách. |
| Trình bày kết quả | 10% | Cập nhật [slide báo cáo](GreenLight-Bao-cao-Android.pptx) theo bản nộp và chạy thử theo phân công. |

Trình tự báo cáo gồm **Trang bìa → Lời cảm ơn hoặc Lời mở đầu → Mục lục → Giới thiệu đề tài → Phương pháp thực hiện → Kết quả đạt được → Kết luận → Tài liệu tham khảo**. Bổ sung ảnh chạy trên điện thoại thật, sơ đồ luồng và minh chứng theo mẫu giảng viên.
